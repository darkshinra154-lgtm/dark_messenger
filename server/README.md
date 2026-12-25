# Digital Chat — Node.js Server (Passport.js + JSON Database)

خادم خفيف ومستقل لتطبيق **ديجيتال شات (Digital Chat)** بدون Firebase أو Supabase.

## المزايا
- **المصادقة عبر Passport.js:**
  - تسجيل الدخول وإنشاء الحساب عبر **البريد الإلكتروني وكلمة المرور** (`passport-local` مع تشفير `scrypt` + Salt).
  - تسجيل الدخول عبر **Google OAuth 2.0** (`passport-google-oauth20` — اختياري عبر متغيرات البيئة).
  - حماية جميع المسارات عبر **JWT Bearer** (`passport-jwt`).
  - **رقم الهاتف اختياري بالكامل** (لا حاجة لبوابة SMS مدفوعة).
- **قاعدة بيانات ملفات JSON داخل `/server/data/`:** كتابة ذرّية آمنة (atomic write + mutex queue) لكل من `users`, `chats`, `messages`, `statuses`, `channels`, `polls`, `events`, `calls`, `meta`.
- **محرك المزامنة الذكي (Offline-First Sync):**
  - `GET /api/health` لفحص توفر الخادم تلقائياً.
  - `POST /api/sync/push` لاستقبال طابور الرسائل والتعديلات المتراكمة دون تكرار (`clientId`).
  - `GET /api/sync/pull?sinceSeq=...` لإرجاع كل الجديد منذ آخر مزامنة.
- **الوقت الحقيقي (WebSocket `/ws`):** حضور متصلين، مؤشر الكتابة، إشعارات الرسائل، وإشارات مكالمات WebRTC.

## التشغيل

```bash
cd server
cp .env.example .env
npm install
npm start
```

## ربط تطبيق الأندرويد بالخادم
- على **محاكي الأندرويد (Emulator)**: `http://10.0.2.2:3000`
- على **هاتف حقيقي (نفس شبكة Wi-Fi)**: `http://<IP-جهازك>:3000`
- يمكنك تعديل رابط الخادم في أي وقت داخل التطبيق من: **الإعدادات ← الخادم والمزامنة**.
- **حتى عند إيقاف الخادم**، يستمر التطبيق في العمل بكامل بياناته المحلية ويزامن كل شيء تلقائياً فور عودة الخادم للعمل!

## مزايا المرحلة الثانية (الوحدات الـ 26 + مساعد Gemini)
- **تفعيل مساعد Gemini الذكي (الوحدة 19):**
  - أضف `GEMINI_API_KEY=<مفتاحك>` داخل `server/.env` (لا يُخزَّن أي مفتاح داخل تطبيق الأندرويد).
  - المسارات المحمية: `/api/ai/status`، `/api/ai/chat`، `/api/ai/summarize`، `/api/ai/translate`، `/api/ai/replies`، `/api/ai/rewrite`.
- **مسارات REST الإضافية:**
  - `/api/communities` (المجتمعات)
  - `/api/broadcasts` (قوائم البث)
  - `/api/business` + `/catalog` + `/quick-replies` (الأعمال)
  - `/api/devices` (الأجهزة المرتبطة)
  - `/api/reports`، `/api/auth/account-info-report`، `/api/backup`
  - `/api/stickers`، `/api/parental/link`، `/api/chats/:chatId/threads`
- **ملفات JSON الجديدة داخل `/server/data/`:** `communities.json`, `broadcasts.json`, `business.json`, `devices.json`, `reports.json`, `stickers.json`, `backups.json`, `parental.json`, `threads.json`.

