const crypto = require('crypto');
const passport = require('passport');
const { Strategy: LocalStrategy } = require('passport-local');
const { Strategy: JwtStrategy, ExtractJwt } = require('passport-jwt');
const { Strategy: GoogleStrategy } = require('passport-google-oauth20');
const jwt = require('jsonwebtoken');
const { readJson, updateJson, nextSequence } = require('../jsonStore');

// Session JWT secret strictly from env; fallback is ephemeral in-memory only for local dev.
const JWT_SECRET = process.env.JWT_SECRET && process.env.JWT_SECRET.trim().length > 0
  ? process.env.JWT_SECRET.trim()
  : crypto.randomBytes(32).toString('hex');

if (!process.env.JWT_SECRET || !process.env.JWT_SECRET.trim()) {
  console.warn('[Auth] JWT_SECRET not set in .env — using an ephemeral random key for this session.');
}

function hashPassword(password) {
  const salt = crypto.randomBytes(16).toString('hex');
  const derived = crypto.scryptSync(String(password), salt, 64).toString('hex');
  return `${salt}:${derived}`;
}

function verifyPassword(password, storedHash) {
  if (!storedHash || typeof storedHash !== 'string' || !storedHash.includes(':')) {
    return false;
  }
  const [salt, keyHex] = storedHash.split(':');
  const derived = crypto.scryptSync(String(password), salt, 64);
  const stored = Buffer.from(keyHex, 'hex');
  if (derived.length !== stored.length) return false;
  return crypto.timingSafeEqual(derived, stored);
}

function sanitizeUser(user) {
  if (!user) return null;
  const { passwordHash, ...safe } = user;
  return safe;
}

function signAuthToken(user) {
  return jwt.sign(
    {
      sub: user.id,
      email: user.email,
      username: user.username,
      provider: user.provider || 'local',
    },
    JWT_SECRET,
    { expiresIn: '30d' }
  );
}

function verifyAuthToken(token) {
  try {
    return jwt.verify(token, JWT_SECRET);
  } catch {
    return null;
  }
}

function isGoogleOAuthEnabled() {
  return Boolean(process.env.GOOGLE_CLIENT_ID && process.env.GOOGLE_CLIENT_SECRET);
}

function configurePassport() {
  // 1. Passport Local Strategy (Email + Password)
  passport.use(
    new LocalStrategy(
      { usernameField: 'email', passwordField: 'password', session: false },
      async (email, password, done) => {
        try {
          const normalized = String(email || '').trim().toLowerCase();
          if (!normalized || !password) {
            return done(null, false, { message: 'Email and password are required.' });
          }
          const users = await readJson('users.json', []);
          const user = users.find((u) => u.email === normalized && !u.deletedAt);
          if (!user || !user.passwordHash) {
            return done(null, false, { message: 'Invalid credentials.' });
          }
          if (!verifyPassword(password, user.passwordHash)) {
            return done(null, false, { message: 'Invalid credentials.' });
          }
          return done(null, user);
        } catch (err) {
          return done(err);
        }
      }
    )
  );

  // 2. Passport JWT Strategy (Bearer tokens for Android app & WebSocket)
  passport.use(
    new JwtStrategy(
      {
        jwtFromRequest: ExtractJwt.fromAuthHeaderAsBearerToken(),
        secretOrKey: JWT_SECRET,
      },
      async (payload, done) => {
        try {
          const users = await readJson('users.json', []);
          const user = users.find((u) => u.id === payload.sub && !u.deletedAt);
          if (!user) return done(null, false);
          return done(null, user);
        } catch (err) {
          return done(err, false);
        }
      }
    )
  );

  // 3. Passport Google OAuth 2.0 Strategy (Optional via env vars)
  if (isGoogleOAuthEnabled()) {
    passport.use(
      new GoogleStrategy(
        {
          clientID: process.env.GOOGLE_CLIENT_ID,
          clientSecret: process.env.GOOGLE_CLIENT_SECRET,
          callbackURL:
            process.env.GOOGLE_CALLBACK_URL || 'http://localhost:3000/api/auth/google/callback',
        },
        async (_accessToken, _refreshToken, profile, done) => {
          try {
            const email =
              profile.emails && profile.emails[0] ? profile.emails[0].value.toLowerCase() : null;
            if (!email) {
              return done(new Error('Google account has no email address.'));
            }
            let matchedUser = null;
            await updateJson('users.json', [], async (users) => {
              matchedUser = users.find((u) => u.email === email && !u.deletedAt);
              const seq = await nextSequence();
              if (!matchedUser) {
                const baseHandle = (profile.displayName || email.split('@')[0])
                  .toLowerCase()
                  .replace(/[^a-z0-9_]/g, '')
                  .slice(0, 18) || 'user';
                let handle = baseHandle;
                let suffix = 1;
                while (users.some((u) => u.username === handle)) {
                  handle = `${baseHandle}${suffix++}`;
                }
                matchedUser = {
                  id: `usr_${crypto.randomUUID()}`,
                  email,
                  username: handle,
                  displayName: profile.displayName || handle,
                  phone: null, // Optional phone number
                  about: 'Hey there! I am using Digital Chat.',
                  avatarUrl:
                    profile.photos && profile.photos[0] ? profile.photos[0].value : null,
                  provider: 'google',
                  googleId: profile.id,
                  twoStepEnabled: false,
                  createdAt: Date.now(),
                  updatedAt: Date.now(),
                  seq,
                };
                users.push(matchedUser);
              } else {
                matchedUser.googleId = profile.id;
                matchedUser.updatedAt = Date.now();
                matchedUser.seq = seq;
              }
              return users;
            });
            return done(null, matchedUser);
          } catch (err) {
            return done(err);
          }
        }
      )
    );
  }
}

module.exports = {
  configurePassport,
  hashPassword,
  verifyPassword,
  sanitizeUser,
  signAuthToken,
  verifyAuthToken,
  isGoogleOAuthEnabled,
};
