require('dotenv').config();
const http = require('http');
const crypto = require('crypto');
const express = require('express');
const cors = require('cors');
const passport = require('passport');
const { initStore, readJson, updateJson, nextSequence, getLatestSequence } = require('./jsonStore');
const {
  configurePassport,
  hashPassword,
  sanitizeUser,
  signAuthToken,
  isGoogleOAuthEnabled,
} = require('./auth/passport');
const { attachWebSocket, sendToUser, getOnlineUserIds } = require('./ws');
const { registerAiRoutes, isGeminiConfigured } = require('./aiProxy');
const { registerExtendedRoutes } = require('./extendedRoutes');

const PORT = Number(process.env.PORT || 3000);
const app = express();
app.disable('x-powered-by');

// Security headers
app.use((_req, res, next) => {
  res.setHeader('X-Content-Type-Options', 'nosniff');
  res.setHeader('Referrer-Policy', 'strict-origin-when-cross-origin');
  next();
});

// Scoped CORS allowlist (never wildcard with credentials)
const allowedOrigins = new Set(
  (process.env.ALLOWED_ORIGINS || 'http://localhost:3000,http://localhost:5173')
    .split(',')
    .map((o) => o.trim())
    .filter(Boolean)
);
app.use(
  cors({
    origin: (origin, callback) => {
      if (!origin || allowedOrigins.has(origin)) return callback(null, true);
      return callback(null, false);
    },
    methods: ['GET', 'POST', 'PATCH', 'PUT', 'DELETE'],
    allowedHeaders: ['Content-Type', 'Authorization'],
  })
);

app.use(express.json({ limit: '5mb' }));
configurePassport();
app.use(passport.initialize());

// Lightweight in-memory rate limiter for auth endpoints
const authHits = new Map();
function authRateLimit(req, res, next) {
  const key = req.ip || 'unknown';
  const now = Date.now();
  const windowMs = 60_000;
  const max = 25;
  const hits = (authHits.get(key) || []).filter((t) => now - t < windowMs);
  if (hits.length >= max) {
    return res.status(429).json({ error: 'Too many authentication attempts. Please wait a minute.' });
  }
  hits.push(now);
  authHits.set(key, hits);
  next();
}

const requireAuth = passport.authenticate('jwt', { session: false });

function isValidEmail(email) {
  return typeof email === 'string' && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());
}

function normalizeHandle(raw, fallback) {
  const cleaned = String(raw || fallback || 'user')
    .trim()
    .toLowerCase()
    .replace(/^@+/, '')
    .replace(/[^a-z0-9_]/g, '')
    .slice(0, 24);
  return cleaned || 'user';
}

// Health check & sync status endpoint (used by Android SyncEngine to detect server online/offline)
app.get('/api/health', async (_req, res) => {
  const latestSeq = await getLatestSequence();
  res.json({
    ok: true,
    service: 'digital-chat-server',
    storage: 'json-files',
    auth: {
      passportLocal: true,
      passportJwt: true,
      googleOAuthConfigured: isGoogleOAuthEnabled(),
      phoneNumberOptional: true,
    },
    ai: {
      geminiConfigured: isGeminiConfigured(),
    },
    onlineUsersCount: getOnlineUserIds().length,
    latestSeq,
    serverTime: Date.now(),
  });
});

// ========================
// AUTH ROUTES (Passport.js)
// ========================

app.post('/api/auth/register', authRateLimit, async (req, res) => {
  try {
    const email = String(req.body?.email || '').trim().toLowerCase();
    const password = String(req.body?.password || '');
    const displayName = String(req.body?.displayName || '').trim().slice(0, 60);
    const rawPhone = req.body?.phone ? String(req.body.phone).trim().slice(0, 24) : null;
    const rawUsername = req.body?.username;

    if (!isValidEmail(email)) {
      return res.status(400).json({ error: 'Please provide a valid email address.' });
    }
    if (password.length < 6) {
      return res.status(400).json({ error: 'Password must be at least 6 characters.' });
    }
    if (!displayName) {
      return res.status(400).json({ error: 'Display name is required.' });
    }

    let createdUser = null;
    let duplicateError = null;
    await updateJson('users.json', [], async (users) => {
      if (users.some((u) => u.email === email && !u.deletedAt)) {
        duplicateError = 'An account with this email already exists.';
        return users;
      }
      const baseHandle = normalizeHandle(rawUsername, displayName || email.split('@')[0]);
      let username = baseHandle;
      let i = 1;
      while (users.some((u) => u.username === username)) {
        username = `${baseHandle}${i++}`;
      }
      const seq = await nextSequence();
      createdUser = {
        id: `usr_${crypto.randomUUID()}`,
        email,
        username,
        displayName,
        phone: rawPhone || null, // Optional
        about: 'Hey there! I am using Digital Chat.',
        avatarUrl: null,
        passwordHash: hashPassword(password),
        provider: 'local',
        twoStepEnabled: false,
        createdAt: Date.now(),
        updatedAt: Date.now(),
        seq,
      };
      users.push(createdUser);
      return users;
    });

    if (duplicateError) {
      return res.status(409).json({ error: duplicateError });
    }

    const token = signAuthToken(createdUser);
    res.status(201).json({ token, user: sanitizeUser(createdUser) });
  } catch (err) {
    console.error('[Register]', err);
    res.status(500).json({ error: 'Could not register account.' });
  }
});

app.post('/api/auth/login', authRateLimit, (req, res, next) => {
  passport.authenticate('local', { session: false }, (err, user, info) => {
    if (err) return next(err);
    if (!user) {
      return res.status(401).json({ error: info?.message || 'Invalid email or password.' });
    }
    const token = signAuthToken(user);
    res.json({ token, user: sanitizeUser(user) });
  })(req, res, next);
});

app.get('/api/auth/google', (req, res, next) => {
  if (!isGoogleOAuthEnabled()) {
    return res.status(501).json({
      error:
        'Google OAuth is not configured yet. Add GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET in server/.env.',
    });
  }
  passport.authenticate('google', { scope: ['profile', 'email'], session: false })(req, res, next);
});

app.get('/api/auth/google/callback', (req, res, next) => {
  if (!isGoogleOAuthEnabled()) {
    return res.status(501).json({ error: 'Google OAuth not configured.' });
  }
  passport.authenticate('google', { session: false }, (err, user) => {
    if (err || !user) {
      return res.status(401).json({ error: 'Google authentication failed.' });
    }
    const token = signAuthToken(user);
    const redirectUri = req.query.state
      ? `digitalchat://oauth?token=${encodeURIComponent(token)}`
      : null;
    if (redirectUri) {
      return res.redirect(redirectUri);
    }
    res.json({ token, user: sanitizeUser(user) });
  })(req, res, next);
});

app.get('/api/auth/me', requireAuth, (req, res) => {
  res.json({ user: sanitizeUser(req.user) });
});

app.patch('/api/auth/profile', requireAuth, async (req, res) => {
  const { displayName, about, phone, username, twoStepEnabled } = req.body || {};
  let updatedUser = null;
  await updateJson('users.json', [], async (users) => {
    const idx = users.findIndex((u) => u.id === req.user.id);
    if (idx === -1) return users;
    const seq = await nextSequence();
    const u = users[idx];
    if (typeof displayName === 'string' && displayName.trim()) {
      u.displayName = displayName.trim().slice(0, 60);
    }
    if (typeof about === 'string') {
      u.about = about.trim().slice(0, 139);
    }
    if (phone === null || typeof phone === 'string') {
      u.phone = phone ? phone.trim().slice(0, 24) : null;
    }
    if (typeof username === 'string' && username.trim()) {
      const candidate = normalizeHandle(username, u.username);
      if (!users.some((x) => x.id !== u.id && x.username === candidate)) {
        u.username = candidate;
      }
    }
    if (typeof twoStepEnabled === 'boolean') {
      u.twoStepEnabled = twoStepEnabled;
    }
    u.updatedAt = Date.now();
    u.seq = seq;
    updatedUser = u;
    return users;
  });
  res.json({ user: sanitizeUser(updatedUser) });
});

app.delete('/api/auth/account', requireAuth, async (req, res) => {
  await updateJson('users.json', [], async (users) => {
    const u = users.find((x) => x.id === req.user.id);
    if (u) {
      u.deletedAt = Date.now();
      u.email = `deleted_${u.id}@deleted.local`;
      u.phone = null;
      u.passwordHash = null;
      u.seq = await nextSequence();
    }
    return users;
  });
  res.json({ ok: true });
});

// ========================
// USER SEARCH
// ========================
app.get('/api/users/search', requireAuth, async (req, res) => {
  const q = String(req.query.q || '').trim().toLowerCase().replace(/^@/, '');
  const users = await readJson('users.json', []);
  const online = new Set(getOnlineUserIds());
  const matches = users
    .filter((u) => !u.deletedAt && u.id !== req.user.id)
    .filter(
      (u) =>
        !q ||
        u.username.toLowerCase().includes(q) ||
        u.displayName.toLowerCase().includes(q) ||
        (u.email && u.email.toLowerCase() === q)
    )
    .slice(0, 30)
    .map((u) => ({
      id: u.id,
      username: u.username,
      displayName: u.displayName,
      about: u.about,
      avatarUrl: u.avatarUrl,
      online: online.has(u.id),
    }));
  res.json({ users: matches });
});

// ========================
// OFFLINE-FIRST SYNC ENGINE
// ========================

async function handleSendMessageAction(user, payload) {
  const clientId = String(payload?.clientId || crypto.randomUUID());
  const chatId = String(payload?.chatId || '');
  if (!chatId) return { status: 'error', error: 'chatId required' };

  let savedMessage = null;
  let participantIds = [];
  await updateJson('chats.json', [], async (chats) => {
    let chat = chats.find((c) => c.id === chatId);
    if (!chat) {
      // Auto-register local chat ID scoped to creator if syncing offline-created chat
      chat = {
        id: chatId,
        type: payload.chatType || 'direct',
        title: payload.chatTitle || 'Chat',
        participantIds: Array.isArray(payload.participantIds)
          ? Array.from(new Set([...payload.participantIds, user.id]))
          : [user.id],
        adminIds: [user.id],
        lastMessageText: '',
        lastMessageAt: Date.now(),
        seq: await nextSequence(),
        createdAt: Date.now(),
      };
      chats.push(chat);
    } else if (!chat.participantIds.includes(user.id)) {
      chat = null;
    }
    if (chat) {
      participantIds = chat.participantIds;
      chat.lastMessageText = String(payload.body || '').slice(0, 120);
      chat.lastMessageAt = Date.now();
      chat.seq = await nextSequence();
    }
    return chats;
  });

  if (participantIds.length === 0) {
    return { status: 'forbidden', error: 'Not a participant in this chat' };
  }

  await updateJson('messages.json', [], async (messages) => {
    // Idempotency check by clientId so retried offline messages never duplicate
    const existing = messages.find((m) => m.clientId === clientId && m.senderId === user.id);
    if (existing) {
      savedMessage = existing;
      return messages;
    }
    const seq = await nextSequence();
    savedMessage = {
      id: `msg_${crypto.randomUUID()}`,
      clientId,
      chatId,
      senderId: user.id,
      senderName: user.displayName,
      type: String(payload.type || 'text'),
      body: String(payload.body || '').slice(0, 65536),
      replyToId: payload.replyToId || null,
      replyPreview: payload.replyPreview || null,
      viewOnce: Boolean(payload.viewOnce),
      scheduledAt: payload.scheduledAt || null,
      reactions: {},
      starredBy: [],
      pinned: false,
      editedAt: null,
      deletedForAll: false,
      status: 'sent',
      createdAt: payload.createdAt || Date.now(),
      updatedAt: Date.now(),
      seq,
    };
    messages.push(savedMessage);
    return messages;
  });

  participantIds.forEach((pid) => {
    sendToUser(pid, 'message:new', savedMessage);
  });

  return {
    clientId,
    serverId: savedMessage.id,
    seq: savedMessage.seq,
    status: 'sent',
  };
}

app.post('/api/sync/push', requireAuth, async (req, res) => {
  const actions = Array.isArray(req.body?.actions) ? req.body.actions.slice(0, 100) : [];
  const acks = [];

  for (const action of actions) {
    try {
      const { id, type, payload } = action || {};
      if (type === 'SEND_MESSAGE') {
        const result = await handleSendMessageAction(req.user, payload);
        acks.push({ actionId: id, ...result });
      } else if (type === 'EDIT_MESSAGE') {
        let updated = null;
        await updateJson('messages.json', [], async (messages) => {
          const msg = messages.find(
            (m) =>
              (m.id === payload?.messageId || m.clientId === payload?.clientId) &&
              m.senderId === req.user.id
          );
          if (msg && Date.now() - msg.createdAt <= 15 * 60 * 1000) {
            msg.body = String(payload.body || '').slice(0, 65536);
            msg.editedAt = Date.now();
            msg.updatedAt = Date.now();
            msg.seq = await nextSequence();
            updated = msg;
          }
          return messages;
        });
        acks.push({ actionId: id, status: updated ? 'ok' : 'skipped', seq: updated?.seq || 0 });
      } else if (type === 'DELETE_MESSAGE') {
        let seq = 0;
        await updateJson('messages.json', [], async (messages) => {
          const msg = messages.find(
            (m) =>
              (m.id === payload?.messageId || m.clientId === payload?.clientId) &&
              m.senderId === req.user.id
          );
          if (msg && payload?.forAll) {
            msg.deletedForAll = true;
            msg.body = '';
            msg.updatedAt = Date.now();
            msg.seq = await nextSequence();
            seq = msg.seq;
          }
          return messages;
        });
        acks.push({ actionId: id, status: 'ok', seq });
      } else if (type === 'REACT_MESSAGE') {
        let seq = 0;
        await updateJson('messages.json', [], async (messages) => {
          const msg = messages.find(
            (m) => m.id === payload?.messageId || m.clientId === payload?.clientId
          );
          if (msg && typeof payload?.emoji === 'string') {
            msg.reactions = msg.reactions || {};
            const list = new Set(msg.reactions[payload.emoji] || []);
            if (list.has(req.user.id)) list.delete(req.user.id);
            else list.add(req.user.id);
            msg.reactions[payload.emoji] = Array.from(list);
            msg.updatedAt = Date.now();
            msg.seq = await nextSequence();
            seq = msg.seq;
          }
          return messages;
        });
        acks.push({ actionId: id, status: 'ok', seq });
      } else if (type === 'POST_STATUS') {
        let statusObj = null;
        await updateJson('statuses.json', [], async (statuses) => {
          const seq = await nextSequence();
          statusObj = {
            id: `st_${crypto.randomUUID()}`,
            clientId: payload?.clientId || null,
            userId: req.user.id,
            userName: req.user.displayName,
            type: payload?.type || 'text',
            text: String(payload?.text || '').slice(0, 700),
            bgColorHex: payload?.bgColorHex || '#00A884',
            privacy: payload?.privacy || 'contacts',
            likes: [],
            views: [],
            createdAt: Date.now(),
            expiresAt: Date.now() + 24 * 60 * 60 * 1000,
            seq,
          };
          statuses.push(statusObj);
          return statuses;
        });
        acks.push({ actionId: id, status: 'ok', serverId: statusObj.id, seq: statusObj.seq });
      } else {
        acks.push({ actionId: id, status: 'ok', seq: await getLatestSequence() });
      }
    } catch (err) {
      acks.push({ actionId: action?.id, status: 'error', error: err.message });
    }
  }

  res.json({
    ok: true,
    acks,
    latestSeq: await getLatestSequence(),
    serverTime: Date.now(),
  });
});

app.get('/api/sync/pull', requireAuth, async (req, res) => {
  const sinceSeq = Number(req.query.sinceSeq || 0);
  const [chats, messages, statuses, channels, calls] = await Promise.all([
    readJson('chats.json', []),
    readJson('messages.json', []),
    readJson('statuses.json', []),
    readJson('channels.json', []),
    readJson('calls.json', []),
  ]);

  const userChats = chats.filter((c) => (c.participantIds || []).includes(req.user.id));
  const userChatIds = new Set(userChats.map((c) => c.id));
  const now = Date.now();

  res.json({
    latestSeq: await getLatestSequence(),
    serverTime: now,
    chats: userChats.filter((c) => (c.seq || 0) > sinceSeq),
    messages: messages.filter((m) => userChatIds.has(m.chatId) && (m.seq || 0) > sinceSeq),
    statuses: statuses.filter((s) => s.expiresAt > now && (s.seq || 0) > sinceSeq),
    channels: channels.filter((ch) => (ch.seq || 0) > sinceSeq),
    calls: calls.filter((ca) => (ca.participantIds || []).includes(req.user.id) && (ca.seq || 0) > sinceSeq),
  });
});

// ========================
// REST RESOURCE ROUTES
// ========================

app.get('/api/chats', requireAuth, async (req, res) => {
  const chats = await readJson('chats.json', []);
  res.json({ chats: chats.filter((c) => (c.participantIds || []).includes(req.user.id)) });
});

app.post('/api/chats', requireAuth, async (req, res) => {
  const { id, type, title, participantIds, description } = req.body || {};
  let chat = null;
  await updateJson('chats.json', [], async (chats) => {
    const seq = await nextSequence();
    chat = {
      id: id || `chat_${crypto.randomUUID()}`,
      type: type || 'direct',
      title: String(title || 'New Chat').slice(0, 100),
      description: String(description || '').slice(0, 512),
      participantIds: Array.from(new Set([...(participantIds || []), req.user.id])),
      adminIds: [req.user.id],
      lastMessageText: '',
      lastMessageAt: Date.now(),
      createdAt: Date.now(),
      seq,
    };
    chats.push(chat);
    return chats;
  });
  res.status(201).json({ chat });
});

app.get('/api/chats/:chatId/messages', requireAuth, async (req, res) => {
  const chats = await readJson('chats.json', []);
  const chat = chats.find((c) => c.id === req.params.chatId);
  if (!chat || !(chat.participantIds || []).includes(req.user.id)) {
    return res.status(403).json({ error: 'Forbidden' });
  }
  const messages = await readJson('messages.json', []);
  res.json({ messages: messages.filter((m) => m.chatId === req.params.chatId) });
});

app.post('/api/chats/:chatId/messages', requireAuth, async (req, res) => {
  const result = await handleSendMessageAction(req.user, {
    ...req.body,
    chatId: req.params.chatId,
  });
  if (result.status === 'forbidden') return res.status(403).json(result);
  res.status(201).json(result);
});

app.get('/api/statuses', requireAuth, async (_req, res) => {
  const now = Date.now();
  const statuses = await readJson('statuses.json', []);
  res.json({ statuses: statuses.filter((s) => s.expiresAt > now) });
});

app.get('/api/channels', requireAuth, async (_req, res) => {
  const channels = await readJson('channels.json', []);
  res.json({ channels });
});

app.post('/api/channels', requireAuth, async (req, res) => {
  let channel = null;
  await updateJson('channels.json', [], async (channels) => {
    const seq = await nextSequence();
    channel = {
      id: `ch_${crypto.randomUUID()}`,
      name: String(req.body?.name || 'Channel').slice(0, 80),
      handle: normalizeHandle(req.body?.handle, req.body?.name),
      description: String(req.body?.description || '').slice(0, 400),
      ownerId: req.user.id,
      followers: [req.user.id],
      posts: [],
      verified: false,
      createdAt: Date.now(),
      seq,
    };
    channels.push(channel);
    return channels;
  });
  res.status(201).json({ channel });
});

app.post('/api/calls/links', requireAuth, async (req, res) => {
  const code = crypto.randomBytes(6).toString('base64url');
  let callRecord = null;
  await updateJson('calls.json', [], async (calls) => {
    const seq = await nextSequence();
    callRecord = {
      id: `call_${crypto.randomUUID()}`,
      linkCode: code,
      type: req.body?.type === 'video' ? 'video' : 'voice',
      hostId: req.user.id,
      participantIds: [req.user.id],
      requiresApproval: Boolean(req.body?.requiresApproval),
      allowGuests: req.body?.allowGuests !== false,
      createdAt: Date.now(),
      seq,
    };
    calls.push(callRecord);
    return calls;
  });
  res.status(201).json({ call: callRecord, joinUrl: `https://digitalchat.local/call/${code}` });
});

registerAiRoutes(app, requireAuth);
registerExtendedRoutes(app, requireAuth);

// Start HTTP + WebSocket server
(async () => {
  await initStore();
  const server = http.createServer(app);
  attachWebSocket(server);
  server.listen(PORT, '0.0.0.0', () => {
    console.log(`[Digital Chat Server] Running on http://localhost:${PORT}`);
    console.log('[Digital Chat Server] Auth: Passport.js (Local + JWT + Google OAuth)');
    console.log('[Digital Chat Server] Database: Atomic JSON files in /server/data');
    console.log(`[Digital Chat Server] Google OAuth enabled: ${isGoogleOAuthEnabled()}`);
  });
})();
