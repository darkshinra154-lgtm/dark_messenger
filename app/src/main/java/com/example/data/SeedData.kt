package com.example.data

import com.example.data.local.CallEntity
import com.example.data.local.ChannelEntity
import com.example.data.local.ChannelPostEntity
import com.example.data.local.ChatEntity
import com.example.data.local.CustomListEntity
import com.example.data.local.MessageEntity
import com.example.data.local.StatusEntity

object SeedData {
    fun chats(): List<ChatEntity> {
        val now = System.currentTimeMillis()
        val m = 60_000L
        return listOf(
            ChatEntity(
                id = "chat_dev_team",
                title = "فريق تطوير ديجيتال شات 🚀",
                subtitle = "12 عضو • 4 متصلون الآن",
                type = "group",
                avatarInitials = "DC",
                avatarColorIndex = 0,
                lastMessageText = "سارة: رفعت تحديث خادم Node.js وملفات JSON الجديدة!",
                lastMessageSender = "سارة",
                lastMessageTime = now - 2 * m,
                lastMessageStatus = "READ",
                lastMessageFromMe = false,
                unreadCount = 3,
                isPinned = true,
                isFavorite = true,
                hasMention = true,
                onlineCount = 4,
                memberCount = 12,
                description = "مجموعة فريق التطوير والتصميم لتنسيق تطبيق ديجيتال شات ومزامنة Passport.js.",
                inviteCode = "DCHAT-DEV-2026",
                permSendAll = true,
                permApproveNew = true,
                permSendHistory = true,
                customListIds = "list_work",
                memberTagsJson = "أحمد منصور:مؤسس|سارة علي:Backend Lead|خالد عمر:UI/UX|يوسف حسن:QA",
                joinRequestsJson = "req1:عمر طارق:مطور أندرويد Kotlin|req2:منى سامي:مصممة منتجات"
            ),
            ChatEntity(
                id = "chat_sara",
                title = "سارة علي",
                subtitle = "Backend Engineer • @sara_dev",
                type = "direct",
                avatarInitials = "سا",
                avatarColorIndex = 3,
                lastMessageText = "تمام، رح أجرب المزامنة لما أفصل الخادم وأرجعه!",
                lastMessageSender = "سارة علي",
                lastMessageTime = now - 14 * m,
                lastMessageStatus = "READ",
                lastMessageFromMe = true,
                unreadCount = 0,
                isPinned = true,
                isFavorite = true,
                isOnline = true,
                customListIds = "list_work"
            ),
            ChatEntity(
                id = "chat_family",
                title = "العائلة الحلوة ❤️",
                subtitle = "8 أعضاء • 2 متصلان الآن",
                type = "group",
                avatarInitials = "عا",
                avatarColorIndex = 4,
                lastMessageText = "الاستطلاع: أين نلتقي يوم الجمعة؟",
                lastMessageSender = "والدتي",
                lastMessageTime = now - 45 * m,
                lastMessageStatus = "READ",
                lastMessageFromMe = false,
                unreadCount = 2,
                isFavorite = true,
                onlineCount = 2,
                memberCount = 8,
                disappearingHours = 168,
                description = "تجمع العائلة والأخبار والمناسبات الأسبوعية.",
                inviteCode = "FAM-2026-JOY",
                customListIds = "list_family",
                memberTagsJson = "أحمد منصور:الابن|والدتي:ملكة البيت|محمد:أخي"
            ),
            ChatEntity(
                id = "chat_khaled",
                title = "خالد عمر",
                subtitle = "Product Designer • @khaled_ux",
                type = "direct",
                avatarInitials = "خا",
                avatarColorIndex = 1,
                lastMessageText = "رسالة صوتية (0:24)",
                lastMessageSender = "خالد عمر",
                lastMessageTime = now - 2 * 60 * m,
                lastMessageStatus = "DELIVERED",
                lastMessageFromMe = false,
                unreadCount = 0,
                draftText = "ممتاز، الألوان الجديدة رائعة جداً",
                isOnline = true
            ),
            ChatEntity(
                id = "chat_self",
                title = "ملاحظاتي (راسل نفسك)",
                subtitle = "مساحتك الخاصة للروابط والمهام",
                type = "self",
                avatarInitials = "أنا",
                avatarColorIndex = 5,
                lastMessageText = "رابط تشغيل الخادم: http://10.0.2.2:3000",
                lastMessageSender = "أنت",
                lastMessageTime = now - 5 * 60 * m,
                lastMessageStatus = "READ",
                lastMessageFromMe = true,
                unreadCount = 0
            ),
            ChatEntity(
                id = "chat_unknown",
                title = "@promo_fast99",
                subtitle = "حساب غير معروف",
                type = "direct",
                avatarInitials = "!",
                avatarColorIndex = 6,
                lastMessageText = "مبروك ربحت جائزة! اضغط على الرابط للتأكيد...",
                lastMessageSender = "@promo_fast99",
                lastMessageTime = now - 9 * 60 * m,
                lastMessageStatus = "READ",
                lastMessageFromMe = false,
                unreadCount = 1,
                isUnknownSender = true,
                isMuted = true
            ),
            ChatEntity(
                id = "chat_archived_news",
                title = "مشاريع سابقة 2025",
                subtitle = "5 أعضاء",
                type = "group",
                avatarInitials = "مس",
                avatarColorIndex = 7,
                lastMessageText = "تم إغلاق المرحلة الأولى بنجاح.",
                lastMessageSender = "يوسف",
                lastMessageTime = now - 48 * 60 * m,
                lastMessageStatus = "READ",
                lastMessageFromMe = false,
                isArchived = true,
                memberCount = 5
            ),
            ChatEntity(
                id = "chat_locked_private",
                title = "محادثة خاصة مقفلة",
                subtitle = "محمية برمز PIN",
                type = "direct",
                avatarInitials = "خ",
                avatarColorIndex = 2,
                lastMessageText = "بيانات الحساب الشخصية والنسخ الاحتياطية",
                lastMessageSender = "أنت",
                lastMessageTime = now - 72 * 60 * m,
                lastMessageStatus = "READ",
                lastMessageFromMe = true,
                isLocked = true
            )
        )
    }

    fun messages(): List<MessageEntity> {
        val now = System.currentTimeMillis()
        val m = 60_000L
        return listOf(
            // Dev Team group messages
            MessageEntity(
                id = "m_dev_1", clientId = "c_dev_1", chatId = "chat_dev_team",
                senderId = "sys", senderName = "النظام", isFromMe = false, type = "system",
                body = "أنشأ أحمد مجموعة فريق تطوير ديجيتال شات • ميزة سجل الرسائل للعضو الجديد مفعّلة",
                createdAt = now - 180 * m, status = "READ"
            ),
            MessageEntity(
                id = "m_dev_2", clientId = "c_dev_2", chatId = "chat_dev_team",
                senderId = "sara", senderName = "سارة علي", isFromMe = false, type = "text",
                body = "يا شباب *Passport.js* شغال الآن على خادم Node.js بدون Firebase! وملفات *JSON* بتتكتب بشكل ذرّي آمن.",
                reactions = "🔥:4|👏:3", myReactions = "🔥", isPinned = true,
                createdAt = now - 90 * m, status = "READ"
            ),
            MessageEntity(
                id = "m_dev_3", clientId = "c_dev_3", chatId = "chat_dev_team",
                senderId = "local_user", senderName = "أحمد منصور", isFromMe = true, type = "text",
                body = "عظيم جداً @سارة! والأجمل إن رقم الهاتف _اختياري_ والتسجيل بيكون بالإيميل أو Google مباشرة.",
                replyToId = "m_dev_2", replyPreview = "سارة: Passport.js شغال الآن على خادم Node.js...",
                reactions = "❤️:3", isStarred = true,
                createdAt = now - 60 * m, status = "READ"
            ),
            MessageEntity(
                id = "m_dev_4", clientId = "c_dev_4", chatId = "chat_dev_team",
                senderId = "khaled", senderName = "خالد عمر", isFromMe = false, type = "poll",
                body = "ما الميزة التي نبرزها أولاً في الإعلان الرسمي؟",
                extraData = "{\"options\":[{\"id\":\"o1\",\"text\":\"المزامنة الذكية دون اتصال\",\"votes\":7},{\"id\":\"o2\",\"text\":\"التعرف التلقائي على 14 لغة\",\"votes\":5},{\"id\":\"o3\",\"text\":\"خادم JSON + Passport.js\",\"votes\":9}],\"multiple\":true,\"anonymous\":false,\"myVotes\":[\"o1\"]}",
                createdAt = now - 35 * m, status = "READ"
            ),
            MessageEntity(
                id = "m_dev_5", clientId = "c_dev_5", chatId = "chat_dev_team",
                senderId = "sara", senderName = "سارة علي", isFromMe = false, type = "event",
                body = "اجتماع مراجعة الإطلاق",
                extraData = "{\"date\":\"الخميس 26 ديسمبر • 8:00 م\",\"location\":\"مكالمة فيديو جماعية (رابط ضيوف)\",\"going\":6,\"maybe\":2,\"notGoing\":1,\"myRsvp\":\"going\"}",
                createdAt = now - 15 * m, status = "READ"
            ),
            MessageEntity(
                id = "m_dev_6", clientId = "c_dev_6", chatId = "chat_dev_team",
                senderId = "sara", senderName = "سارة علي", isFromMe = false, type = "text",
                body = "@all رفعت تحديث خادم Node.js وملفات JSON الجديدة! جربوا المزامنة الفورية الآن.",
                reactions = "👍:2",
                createdAt = now - 2 * m, status = "READ"
            ),
            // Sara direct
            MessageEntity(
                id = "m_sara_1", clientId = "c_sara_1", chatId = "chat_sara",
                senderId = "sara", senderName = "سارة علي", isFromMe = false, type = "text",
                body = "أهلاً أحمد! شفت واجهة ديجيتال شات الجديدة؟ مطابقة لأحدث تطبيقات التواصل!",
                createdAt = now - 40 * m, status = "READ"
            ),
            MessageEntity(
                id = "m_sara_2", clientId = "c_sara_2", chatId = "chat_sara",
                senderId = "local_user", senderName = "أحمد منصور", isFromMe = true, type = "text",
                body = "إيه جداً! والأهم لو فصلتي الخادم `Ctrl+C` كل المحادثات بتفضل شغالة وبتتزامن أول ما يرجع.",
                translatedBody = "Yes very much! And importantly if you stop the server all chats stay working and sync back automatically.",
                createdAt = now - 14 * m, status = "READ"
            ),
            // Khaled direct (voice + video note)
            MessageEntity(
                id = "m_kh_1", clientId = "c_kh_1", chatId = "chat_khaled",
                senderId = "khaled", senderName = "خالد عمر", isFromMe = false, type = "voice",
                body = "رسالة صوتية",
                extraData = "{\"durationSec\":24,\"transcript\":\"السلام عليكم أحمد، جهزت لك ألوان الوضع الليلي والخط العربي Cairo والكل طالع ممتاز!\"}",
                createdAt = now - 130 * m, status = "READ"
            ),
            MessageEntity(
                id = "m_kh_2", clientId = "c_kh_2", chatId = "chat_khaled",
                senderId = "khaled", senderName = "خالد عمر", isFromMe = false, type = "video_note",
                body = "فيديو دائري • 0:18",
                extraData = "{\"durationSec\":18,\"drawable\":\"img_status_coffee\"}",
                createdAt = now - 120 * m, status = "DELIVERED"
            ),
            // Family group
            MessageEntity(
                id = "m_fam_1", clientId = "c_fam_1", chatId = "chat_family",
                senderId = "mom", senderName = "والدتي", isFromMe = false, type = "poll",
                body = "أين نلتقي يوم الجمعة؟",
                extraData = "{\"options\":[{\"id\":\"f1\",\"text\":\"الحديقة المركزية\",\"votes\":4},{\"id\":\"f2\",\"text\":\"البيت مع القهوة\",\"votes\":3}],\"multiple\":false,\"anonymous\":false,\"myVotes\":[]}",
                createdAt = now - 45 * m, status = "READ"
            ),
            // Self notes
            MessageEntity(
                id = "m_self_1", clientId = "c_self_1", chatId = "chat_self",
                senderId = "local_user", senderName = "أنت", isFromMe = true, type = "text",
                body = "أوامر تشغيل الخادم:\n`cd server && npm install && npm start`\nرابط المحاكي: http://10.0.2.2:3000",
                isStarred = true, isKept = true,
                createdAt = now - 5 * 60 * m, status = "READ"
            ),
            // Unknown sender scam alert demo
            MessageEntity(
                id = "m_unk_1", clientId = "c_unk_1", chatId = "chat_unknown",
                senderId = "promo", senderName = "@promo_fast99", isFromMe = false, type = "text",
                body = "مبروك ربحت جائزة! اضغط على الرابط للتأكيد وإرسال بيانات حسابك فوراً.",
                createdAt = now - 9 * 60 * m, status = "READ"
            ),
            // Scheduled message sample
            MessageEntity(
                id = "m_sched_1", clientId = "c_sched_1", chatId = "chat_dev_team",
                senderId = "local_user", senderName = "أحمد منصور", isFromMe = true, type = "text",
                body = "تذكير: اختبار المزامنة الكاملة غداً الساعة 10 صباحاً!",
                scheduledAt = now + 24L * 60 * m,
                status = "PENDING",
                createdAt = now
            )
        )
    }

    fun statuses(): List<StatusEntity> {
        val now = System.currentTimeMillis()
        val h = 3_600_000L
        return listOf(
            StatusEntity(
                id = "st_sara", userId = "sara", userName = "سارة علي",
                type = "image", text = "أجمل غروب بعد إنهاء تطوير خادم ديجيتال شات 🌅",
                drawableName = "img_status_sunset", bgColorHex = 0xFF0F766E,
                likesCount = 14, viewsCount = 39, createdAt = now - 2 * h
            ),
            StatusEntity(
                id = "st_khaled", userId = "khaled", userName = "خالد عمر",
                type = "image", text = "قهوة الصباح مع تصميم واجهات جديدة ☕",
                drawableName = "img_status_coffee", bgColorHex = 0xFF78350F,
                likesCount = 9, viewsCount = 27, createdAt = now - 4 * h
            ),
            StatusEntity(
                id = "st_group_dev", userId = "dev", userName = "فريق تطوير ديجيتال شات",
                isGroupStatus = true, groupName = "فريق تطوير ديجيتال شات 🚀",
                type = "text", text = "حالة المجموعة: تم تفعيل نظام المزامنة الذكية Outbox + Delta Sync بنجاح ✨",
                bgColorHex = 0xFF008069, likesCount = 11, viewsCount = 12, createdAt = now - 1 * h
            ),
            StatusEntity(
                id = "st_youssef", userId = "youssef", userName = "يوسف حسن",
                type = "text", text = "اختبار التطبيق على 14 لغة — RTL و LTR يعملان بسلاسة!",
                bgColorHex = 0xFF1D4ED8, isViewed = true, likesCount = 5, viewsCount = 18, createdAt = now - 8 * h
            )
        )
    }

    fun channels(): List<ChannelEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            ChannelEntity(
                id = "ch_dc_news", name = "أخبار ديجيتال شات", handle = "digitalchat",
                description = "القناة الرسمية لآخر تحديثات ومزايا ديجيتال شات وإصدارات خادم Node.js.",
                followersCount = 148200, isFollowed = true, isMuted = true, isVerified = true,
                bannerDrawable = "img_channel_tech", avatarColorIndex = 0,
                latestPostText = "الإصدار الجديد يدعم المزامنة دون اتصال والتعرف التلقائي على لغة الجهاز!",
                latestPostTime = now - 3 * 3_600_000L, latestPostViews = 42150,
                latestPostReactions = "🔥:1240|❤️:890|👏:420"
            ),
            ChannelEntity(
                id = "ch_tech_ar", name = "التقنية بالعربي", handle = "techarabic",
                description = "شروحات يومية في تطوير تطبيقات الأندرويد وNode.js وأمن المعلومات.",
                followersCount = 92400, isFollowed = true, isMuted = true, isVerified = true,
                avatarColorIndex = 1,
                latestPostText = "كيف تبني تطبيق مراسلة مستقل باستخدام Passport.js وملفات JSON فقط؟",
                latestPostTime = now - 7 * 3_600_000L, latestPostViews = 18300,
                latestPostReactions = "👍:610|💡:340"
            ),
            ChannelEntity(
                id = "ch_design_hub", name = "إلهام UI/UX", handle = "designhub",
                description = "أحدث اتجاهات تصميم تطبيقات التواصل الاجتماعي لعام 2026.",
                followersCount = 56100, isFollowed = false, isMuted = true, isVerified = false,
                avatarColorIndex = 3,
                latestPostText = "بساطة التباين في الوضع الليلي تريح العين وترفع مدة القراءة بنسبة 35%.",
                latestPostTime = now - 12 * 3_600_000L, latestPostViews = 9400,
                latestPostReactions = "✨:280|❤️:190"
            ),
            ChannelEntity(
                id = "ch_open_dev", name = "Open Source Radar", handle = "opensource",
                description = "Daily highlights from modern open-source mobile & backend tools.",
                followersCount = 210500, isFollowed = false, isMuted = true, isVerified = true,
                avatarColorIndex = 5,
                latestPostText = "Atomic file storage + queue serialization keeps JSON stores safe for lightweight apps.",
                latestPostTime = now - 20 * 3_600_000L, latestPostViews = 31200,
                latestPostReactions = "🚀:750|👍:410"
            )
        )
    }

    fun channelPosts(): List<ChannelPostEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            ChannelPostEntity(
                id = "cp_1", channelId = "ch_dc_news", type = "image",
                body = "أهلاً بكم في القناة الرسمية! أطلقنا اليوم محرك المزامنة الذكية: إذا توقف خادم Node.js تبقى محادثاتك كاملة وتتم المزامنة تلقائياً فور عودته.",
                drawableName = "img_channel_tech", viewsCount = 42150,
                reactions = "🔥:1240|❤️:890|👏:420", createdAt = now - 3 * 3_600_000L
            ),
            ChannelPostEntity(
                id = "cp_2", channelId = "ch_dc_news", type = "text",
                body = "رقم الهاتف أصبح اختيارياً بالكامل! سجّل بالبريد الإلكتروني وكلمة المرور أو Google عبر Passport.js.",
                viewsCount = 28900, reactions = "👍:730|🎉:510", createdAt = now - 24 * 3_600_000L
            ),
            ChannelPostEntity(
                id = "cp_3", channelId = "ch_tech_ar", type = "text",
                body = "نصيحة برمجية: استخدم دائماً clientId فريد لكل رسالة صادرة لضمان عدم تكرار الرسائل عند إعادة المحاولة!",
                viewsCount = 18300, reactions = "💡:340|👍:610", createdAt = now - 7 * 3_600_000L
            )
        )
    }

    fun calls(): List<CallEntity> {
        val now = System.currentTimeMillis()
        val m = 60_000L
        return listOf(
            CallEntity(
                id = "call_1", contactName = "سارة علي", contactInitials = "سا",
                avatarColorIndex = 3, isVideo = true, direction = "incoming",
                durationSec = 342, isFavorite = true, timestamp = now - 30 * m
            ),
            CallEntity(
                id = "call_2", contactName = "فريق تطوير ديجيتال شات 🚀", contactInitials = "DC",
                avatarColorIndex = 0, isVideo = true, direction = "outgoing",
                isGroup = true, participantsCount = 5, durationSec = 1280,
                isFavorite = true, timestamp = now - 4 * 60 * m
            ),
            CallEntity(
                id = "call_3", contactName = "خالد عمر", contactInitials = "خا",
                avatarColorIndex = 1, isVideo = false, direction = "missed",
                durationSec = 0, timestamp = now - 10 * 60 * m
            ),
            CallEntity(
                id = "call_4", contactName = "العائلة الحلوة ❤️", contactInitials = "عا",
                avatarColorIndex = 4, isVideo = false, direction = "incoming",
                isGroup = true, participantsCount = 4, durationSec = 615,
                timestamp = now - 26 * 60 * m
            )
        )
    }

    fun customLists(): List<CustomListEntity> = listOf(
        CustomListEntity(id = "list_work", name = "العمل", emoji = "💼", sortOrder = 0),
        CustomListEntity(id = "list_family", name = "العائلة", emoji = "🏡", sortOrder = 1)
    )
}
