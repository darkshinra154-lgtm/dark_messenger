const fs = require('fs');
const fsp = fs.promises;
const path = require('path');
const crypto = require('crypto');

const DATA_DIR = path.resolve(__dirname, '..', 'data');
const ALLOWED_FILES = new Set([
  'users.json',
  'chats.json',
  'messages.json',
  'statuses.json',
  'channels.json',
  'polls.json',
  'events.json',
  'calls.json',
  'communities.json',
  'broadcasts.json',
  'business.json',
  'devices.json',
  'reports.json',
  'stickers.json',
  'backups.json',
  'parental.json',
  'threads.json',
  'meta.json',
]);

const writeQueues = new Map();

function resolveSafePath(fileName) {
  if (!ALLOWED_FILES.has(fileName)) {
    throw new Error(`Disallowed database file: ${fileName}`);
  }
  const resolved = path.resolve(DATA_DIR, fileName);
  if (!resolved.startsWith(DATA_DIR + path.sep)) {
    throw new Error('Invalid storage path');
  }
  return resolved;
}

async function ensureDir() {
  await fsp.mkdir(DATA_DIR, { recursive: true });
}

async function readJson(fileName, fallback) {
  await ensureDir();
  const target = resolveSafePath(fileName);
  try {
    const raw = await fsp.readFile(target, 'utf8');
    return JSON.parse(raw);
  } catch (err) {
    if (err.code === 'ENOENT') {
      await writeJsonAtomic(fileName, fallback);
      return fallback;
    }
    throw err;
  }
}

async function writeJsonAtomic(fileName, data) {
  await ensureDir();
  const target = resolveSafePath(fileName);
  const tmpPath = `${target}.${crypto.randomBytes(6).toString('hex')}.tmp`;
  const payload = JSON.stringify(data, null, 2);
  await fsp.writeFile(tmpPath, payload, 'utf8');
  await fsp.rename(tmpPath, target);
}

async function updateJson(fileName, fallback, updater) {
  const prev = writeQueues.get(fileName) || Promise.resolve();
  let result;
  const next = prev
    .catch(() => {})
    .then(async () => {
      const current = await readJson(fileName, fallback);
      const updated = await updater(current);
      const toWrite = updated === undefined ? current : updated;
      await writeJsonAtomic(fileName, toWrite);
      result = toWrite;
    });
  writeQueues.set(fileName, next);
  await next;
  return result;
}

async function nextSequence() {
  let seq = 1;
  await updateJson('meta.json', { latestSeq: 0, updatedAt: Date.now() }, (meta) => {
    seq = (meta.latestSeq || 0) + 1;
    meta.latestSeq = seq;
    meta.updatedAt = Date.now();
    return meta;
  });
  return seq;
}

async function getLatestSequence() {
  const meta = await readJson('meta.json', { latestSeq: 0, updatedAt: Date.now() });
  return meta.latestSeq || 0;
}

async function initStore() {
  await ensureDir();
  const defaults = [
    ['users.json', []],
    ['chats.json', []],
    ['messages.json', []],
    ['statuses.json', []],
    ['channels.json', []],
    ['polls.json', []],
    ['events.json', []],
    ['calls.json', []],
    ['communities.json', []],
    ['broadcasts.json', []],
    ['business.json', { profiles: {}, catalog: [], labels: [], quickReplies: [] }],
    ['devices.json', []],
    ['reports.json', []],
    ['stickers.json', []],
    ['backups.json', []],
    ['parental.json', []],
    ['threads.json', []],
    ['meta.json', { latestSeq: 0, updatedAt: Date.now() }],
  ];
  for (const [file, fallback] of defaults) {
    await readJson(file, fallback);
  }
}

module.exports = {
  DATA_DIR,
  initStore,
  readJson,
  updateJson,
  nextSequence,
  getLatestSequence,
};
