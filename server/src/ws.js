const { WebSocketServer } = require('ws');
const { verifyAuthToken } = require('./auth/passport');

const userSockets = new Map();

function addClient(userId, ws) {
  if (!userSockets.has(userId)) {
    userSockets.set(userId, new Set());
  }
  userSockets.get(userId).add(ws);
}

function removeClient(userId, ws) {
  const set = userSockets.get(userId);
  if (!set) return;
  set.delete(ws);
  if (set.size === 0) userSockets.delete(userId);
}

function sendToUser(userId, event, data) {
  const set = userSockets.get(userId);
  if (!set) return;
  const payload = JSON.stringify({ event, data, ts: Date.now() });
  for (const ws of set) {
    if (ws.readyState === 1) {
      ws.send(payload);
    }
  }
}

function broadcastPresence(userId, online) {
  const payload = JSON.stringify({
    event: 'presence',
    data: { userId, online, lastSeen: Date.now() },
    ts: Date.now(),
  });
  for (const set of userSockets.values()) {
    for (const ws of set) {
      if (ws.readyState === 1) ws.send(payload);
    }
  }
}

function getOnlineUserIds() {
  return Array.from(userSockets.keys());
}

function attachWebSocket(server) {
  const wss = new WebSocketServer({ server, path: '/ws' });

  wss.on('connection', (ws, req) => {
    const url = new URL(req.url || '/ws', 'http://localhost');
    const token = url.searchParams.get('token');
    const decoded = token ? verifyAuthToken(token) : null;

    if (!decoded || !decoded.sub) {
      ws.close(4401, 'Unauthorized');
      return;
    }

    const userId = decoded.sub;
    ws.userId = userId;
    addClient(userId, ws);
    broadcastPresence(userId, true);

    ws.send(
      JSON.stringify({
        event: 'connected',
        data: { userId, onlineUsers: getOnlineUserIds() },
        ts: Date.now(),
      })
    );

    ws.on('message', (raw) => {
      try {
        const msg = JSON.parse(String(raw));
        if (!msg || typeof msg.event !== 'string') return;
        const { event, data } = msg;

        if (event === 'typing' && Array.isArray(data?.participantIds)) {
          data.participantIds
            .filter((id) => id !== userId)
            .forEach((id) =>
              sendToUser(id, 'typing', {
                chatId: data.chatId,
                userId,
                isTyping: Boolean(data.isTyping),
              })
            );
        }

        // WebRTC signaling relay (offer / answer / ice / hangup)
        if (
          ['call:offer', 'call:answer', 'call:ice', 'call:hangup', 'call:ring'].includes(event) &&
          typeof data?.targetUserId === 'string'
        ) {
          sendToUser(data.targetUserId, event, { ...data, fromUserId: userId });
        }
      } catch {
        // Ignore malformed packets safely
      }
    });

    ws.on('close', () => {
      removeClient(userId, ws);
      if (!userSockets.has(userId)) {
        broadcastPresence(userId, false);
      }
    });
  });

  return wss;
}

module.exports = {
  attachWebSocket,
  sendToUser,
  getOnlineUserIds,
};
