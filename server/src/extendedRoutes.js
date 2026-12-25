const crypto = require('crypto');
const { readJson, updateJson, nextSequence } = require('./jsonStore');

function registerExtendedRoutes(app, requireAuth) {
  // ===== Unit 8: Communities =====
  app.get('/api/communities', requireAuth, async (req, res) => {
    const communities = await readJson('communities.json', []);
    res.json({ communities: communities.filter((c) => (c.memberIds || []).includes(req.user.id)) });
  });

  app.post('/api/communities', requireAuth, async (req, res) => {
    let created = null;
    await updateJson('communities.json', [], async (list) => {
      const seq = await nextSequence();
      created = {
        id: `comm_${crypto.randomUUID()}`,
        name: String(req.body?.name || 'Community').slice(0, 100),
        description: String(req.body?.description || '').slice(0, 512),
        guidelines: String(req.body?.guidelines || '').slice(0, 800),
        ownerId: req.user.id,
        memberIds: [req.user.id],
        subGroupIds: Array.isArray(req.body?.subGroupIds) ? req.body.subGroupIds : [],
        inviteCode: `COM-${crypto.randomBytes(4).toString('hex').toUpperCase()}`,
        createdAt: Date.now(),
        seq,
      };
      list.push(created);
      return list;
    });
    res.status(201).json({ community: created });
  });

  // ===== Unit 13: Broadcast Lists =====
  app.get('/api/broadcasts', requireAuth, async (req, res) => {
    const broadcasts = await readJson('broadcasts.json', []);
    res.json({ broadcasts: broadcasts.filter((b) => b.ownerId === req.user.id) });
  });

  app.post('/api/broadcasts', requireAuth, async (req, res) => {
    let created = null;
    await updateJson('broadcasts.json', [], async (list) => {
      const seq = await nextSequence();
      created = {
        id: `bcast_${crypto.randomUUID()}`,
        ownerId: req.user.id,
        name: String(req.body?.name || 'Broadcast').slice(0, 80),
        recipientIds: Array.isArray(req.body?.recipientIds) ? req.body.recipientIds.slice(0, 256) : [],
        lastMessageText: '',
        lastSentAt: 0,
        createdAt: Date.now(),
        seq,
      };
      list.push(created);
      return list;
    });
    res.status(201).json({ broadcast: created });
  });

  // ===== Unit 20: Business Profile, Catalog, Labels, Quick Replies =====
  app.get('/api/business', requireAuth, async (req, res) => {
    const biz = await readJson('business.json', { profiles: {}, catalog: [], labels: [], quickReplies: [] });
    res.json({
      profile: biz.profiles[req.user.id] || null,
      catalog: (biz.catalog || []).filter((i) => i.ownerId === req.user.id),
      labels: (biz.labels || []).filter((l) => l.ownerId === req.user.id),
      quickReplies: (biz.quickReplies || []).filter((q) => q.ownerId === req.user.id),
    });
  });

  app.post('/api/business/catalog', requireAuth, async (req, res) => {
    let item = null;
    await updateJson('business.json', { profiles: {}, catalog: [], labels: [], quickReplies: [] }, (biz) => {
      item = {
        id: `prod_${crypto.randomUUID()}`,
        ownerId: req.user.id,
        name: String(req.body?.name || 'Product').slice(0, 80),
        price: Number(req.body?.price || 0),
        currency: String(req.body?.currency || 'USD').slice(0, 8),
        description: String(req.body?.description || '').slice(0, 400),
        createdAt: Date.now(),
      };
      biz.catalog = biz.catalog || [];
      biz.catalog.push(item);
      return biz;
    });
    res.status(201).json({ item });
  });

  app.post('/api/business/quick-replies', requireAuth, async (req, res) => {
    let qr = null;
    await updateJson('business.json', { profiles: {}, catalog: [], labels: [], quickReplies: [] }, (biz) => {
      qr = {
        id: `qr_${crypto.randomUUID()}`,
        ownerId: req.user.id,
        shortcut: String(req.body?.shortcut || 'hi').replace(/^\/+/, '').slice(0, 20),
        text: String(req.body?.text || '').slice(0, 500),
      };
      biz.quickReplies = biz.quickReplies || [];
      biz.quickReplies.push(qr);
      return biz;
    });
    res.status(201).json({ quickReply: qr });
  });

  // ===== Unit 16: Linked Devices (max 4 + primary phone) =====
  app.get('/api/devices', requireAuth, async (req, res) => {
    const devices = await readJson('devices.json', []);
    res.json({ devices: devices.filter((d) => d.userId === req.user.id && !d.revokedAt) });
  });

  app.post('/api/devices/link', requireAuth, async (req, res) => {
    let device = null;
    await updateJson('devices.json', [], (devices) => {
      const active = devices.filter((d) => d.userId === req.user.id && !d.revokedAt);
      if (active.length >= 4) {
        return devices;
      }
      device = {
        id: `dev_${crypto.randomUUID()}`,
        userId: req.user.id,
        name: String(req.body?.name || 'Web Browser').slice(0, 60),
        platform: String(req.body?.platform || 'Web').slice(0, 30),
        linkedAt: Date.now(),
        lastActiveAt: Date.now(),
        revokedAt: null,
      };
      devices.push(device);
      return devices;
    });
    if (!device) return res.status(409).json({ error: 'Maximum of 4 linked devices reached.' });
    res.status(201).json({ device });
  });

  app.delete('/api/devices/:id', requireAuth, async (req, res) => {
    await updateJson('devices.json', [], (devices) => {
      const d = devices.find((x) => x.id === req.params.id && x.userId === req.user.id);
      if (d) d.revokedAt = Date.now();
      return devices;
    });
    res.json({ ok: true });
  });

  // ===== Unit 17: Reports & Request Account Info =====
  app.post('/api/reports', requireAuth, async (req, res) => {
    let report = null;
    await updateJson('reports.json', [], (reports) => {
      report = {
        id: `rep_${crypto.randomUUID()}`,
        reporterId: req.user.id,
        targetType: String(req.body?.targetType || 'message').slice(0, 30),
        targetId: String(req.body?.targetId || '').slice(0, 80),
        reason: String(req.body?.reason || '').slice(0, 300),
        createdAt: Date.now(),
        status: 'received',
      };
      reports.push(report);
      return reports;
    });
    res.status(201).json({ report });
  });

  app.get('/api/auth/account-info-report', requireAuth, async (req, res) => {
    const [chats, messages, devices] = await Promise.all([
      readJson('chats.json', []),
      readJson('messages.json', []),
      readJson('devices.json', []),
    ]);
    res.json({
      generatedAt: Date.now(),
      user: { id: req.user.id, email: req.user.email, username: req.user.username, displayName: req.user.displayName, phone: req.user.phone },
      chatsCount: chats.filter((c) => (c.participantIds || []).includes(req.user.id)).length,
      messagesSentCount: messages.filter((m) => m.senderId === req.user.id).length,
      linkedDevicesCount: devices.filter((d) => d.userId === req.user.id && !d.revokedAt).length,
    });
  });

  // ===== Unit 18: Encrypted Backup Metadata =====
  app.post('/api/backup', requireAuth, async (req, res) => {
    let backup = null;
    await updateJson('backups.json', [], (backups) => {
      backup = {
        id: `bkp_${crypto.randomUUID()}`,
        userId: req.user.id,
        encrypted: Boolean(req.body?.encrypted),
        sizeBytes: Number(req.body?.sizeBytes || 0),
        payloadPreview: String(req.body?.payload || '').slice(0, 12000),
        createdAt: Date.now(),
      };
      backups.push(backup);
      return backups;
    });
    res.status(201).json({ backup: { id: backup.id, encrypted: backup.encrypted, createdAt: backup.createdAt } });
  });

  // ===== Unit 6: Stickers =====
  app.get('/api/stickers', requireAuth, async (_req, res) => {
    const stickers = await readJson('stickers.json', []);
    res.json({ stickers });
  });

  app.post('/api/stickers', requireAuth, async (req, res) => {
    let sticker = null;
    await updateJson('stickers.json', [], (stickers) => {
      sticker = {
        id: `stk_${crypto.randomUUID()}`,
        ownerId: req.user.id,
        label: String(req.body?.label || 'Sticker').slice(0, 40),
        emoji: String(req.body?.emoji || '✨').slice(0, 10),
        packName: String(req.body?.packName || 'My Stickers').slice(0, 40),
        createdAt: Date.now(),
      };
      stickers.push(sticker);
      return stickers;
    });
    res.status(201).json({ sticker });
  });

  // ===== Unit 22: Parental Controls =====
  app.post('/api/parental/link', requireAuth, async (req, res) => {
    let link = null;
    await updateJson('parental.json', [], (links) => {
      link = {
        id: `par_${crypto.randomUUID()}`,
        parentId: req.user.id,
        teenHandle: String(req.body?.teenHandle || '').slice(0, 40),
        code: crypto.randomBytes(3).toString('hex').toUpperCase(),
        aiLimit: String(req.body?.aiLimit || '13+').slice(0, 20),
        createdAt: Date.now(),
      };
      links.push(link);
      return links;
    });
    res.status(201).json({ link });
  });

  // ===== Unit 26: Group Threads =====
  app.get('/api/chats/:chatId/threads', requireAuth, async (req, res) => {
    const threads = await readJson('threads.json', []);
    res.json({ threads: threads.filter((t) => t.chatId === req.params.chatId) });
  });

  app.post('/api/chats/:chatId/threads', requireAuth, async (req, res) => {
    let thread = null;
    await updateJson('threads.json', [], (threads) => {
      thread = {
        id: `thr_${crypto.randomUUID()}`,
        chatId: req.params.chatId,
        title: String(req.body?.title || 'Topic').slice(0, 80),
        createdBy: req.user.id,
        createdAt: Date.now(),
      };
      threads.push(thread);
      return threads;
    });
    res.status(201).json({ thread });
  });
}

module.exports = { registerExtendedRoutes };
