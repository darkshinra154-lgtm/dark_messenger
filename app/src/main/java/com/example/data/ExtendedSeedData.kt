package com.example.data

import com.example.data.local.BroadcastListEntity
import com.example.data.local.BusinessLabelEntity
import com.example.data.local.CatalogItemEntity
import com.example.data.local.CommunityEntity
import com.example.data.local.GroupThreadEntity
import com.example.data.local.LinkedDeviceEntity
import com.example.data.local.MessageTemplateEntity
import com.example.data.local.QuickReplyEntity
import com.example.data.local.SecurityAlertEntity
import com.example.data.local.StickerEntity

object ExtendedSeedData {
    fun communities(): List<CommunityEntity> = listOf(
        CommunityEntity(
            id = "comm_builders",
            name = "مجتمع مطوّري ديجيتال شات",
            description = "مجتمع يجمع مطوّري الأندرويد وNode.js ومصممي واجهات التواصل.",
            guidelines = "الالتزام بالاحترام المتبادل • مشاركة المعرفة • منع الإعلانات المزعجة.",
            memberCount = 418,
            subGroupsCount = 4,
            subGroupNames = "إعلانات المجتمع|تطوير Android Compose|خادم Node.js & Passport|تصميم UI/UX",
            inviteCode = "COM-DEV26",
            latestAnnouncement = "تم إطلاق تحديث الوحدات الـ 26 الكاملة مع وسيط Gemini API الآمن!"
        ),
        CommunityEntity(
            id = "comm_creators",
            name = "صنّاع المحتوى الرقمي",
            description = "تبادل أفكار التصميم، الصوتيات، ونصائح إدارة القنوات.",
            guidelines = "شارك أعمالك مع وصف موجز • احترم حقوق الملكية.",
            memberCount = 192,
            subGroupsCount = 2,
            subGroupNames = "إعلانات الصنّاع|ورشة التصميم والصوت",
            inviteCode = "COM-CRT26",
            latestAnnouncement = "لقاء الخميس القادم حول تطوير القنوات ونمو المتابعين."
        )
    )

    fun broadcasts(): List<BroadcastListEntity> = listOf(
        BroadcastListEntity(
            id = "bcast_team",
            name = "تحديثات الفريق الأسبوعية",
            recipientsSummary = "سارة علي|خالد عمر|يوسف حسن",
            recipientsCount = 3,
            lastMessage = "تم رفع النسخة الجديدة على خادم Node.js!",
            lastSentAt = System.currentTimeMillis() - 6 * 3_600_000L
        ),
        BroadcastListEntity(
            id = "bcast_clients",
            name = "العملاء المميّزون (VIP)",
            recipientsSummary = "سارة علي|خالد عمر",
            recipientsCount = 2,
            lastMessage = "خصم خاص 20% على باقة الأعمال هذا الشهر ✨",
            lastSentAt = System.currentTimeMillis() - 30 * 3_600_000L
        )
    )

    fun catalog(): List<CatalogItemEntity> = listOf(
        CatalogItemEntity(id = "cat_1", name = "باقة إعداد خادم Node.js", price = 49.0, currency = "USD", description = "تهيئة Passport.js + SSL + نسخ JSON احتياطي."),
        CatalogItemEntity(id = "cat_2", name = "حزمة تصميم UI/UX مخصصة", price = 79.0, currency = "USD", description = "هوية كاملة مع سمات نهارية وليلية وRTL."),
        CatalogItemEntity(id = "cat_3", name = "استشارة معمارية أندرويد", price = 35.0, currency = "USD", description = "مراجعة المزامنة دون اتصال وRoom وCompose.")
    )

    fun quickReplies(): List<QuickReplyEntity> = listOf(
        QuickReplyEntity(id = "qr_1", shortcut = "hello", text = "أهلاً وسهلاً بك في ديجيتال شات! كيف يمكننا مساعدتك اليوم؟"),
        QuickReplyEntity(id = "qr_2", shortcut = "hours", text = "ساعات العمل: الأحد إلى الخميس من 9 صباحاً حتى 6 مساءً."),
        QuickReplyEntity(id = "qr_3", shortcut = "server", text = "رابط الخادم المحلي: http://10.0.2.2:3000 (بدون Firebase).")
    )

    fun labels(): List<BusinessLabelEntity> = listOf(
        BusinessLabelEntity(id = "lbl_new", name = "عميل جديد", colorHex = 0xFF00A884),
        BusinessLabelEntity(id = "lbl_pay", name = "بانتظار الدفع", colorHex = 0xFFF59E0B),
        BusinessLabelEntity(id = "lbl_done", name = "مدفوع", colorHex = 0xFF2563EB),
        BusinessLabelEntity(id = "lbl_vip", name = "VIP", colorHex = 0xFF7C3AED)
    )

    fun devices(): List<LinkedDeviceEntity> = listOf(
        LinkedDeviceEntity(id = "dev_phone", name = "هاتفك الأساسي (Android)", platform = "Android", isPrimary = true),
        LinkedDeviceEntity(id = "dev_web", name = "Chrome • Windows Desktop", platform = "Web", lastActiveAt = System.currentTimeMillis() - 12 * 60_000L)
    )

    fun stickers(): List<StickerEntity> = listOf(
        StickerEntity(id = "stk_1", label = "ممتاز!", emoji = "🔥", packName = "ديجيتال شات", isFavorite = true),
        StickerEntity(id = "stk_2", label = "أهلاً", emoji = "👋", packName = "ديجيتال شات"),
        StickerEntity(id = "stk_3", label = "حب كبير", emoji = "❤️", packName = "تأثيرات Plus", isFavorite = true, hasEffect = true),
        StickerEntity(id = "stk_4", label = "احتفال", emoji = "🎉", packName = "تأثيرات Plus", hasEffect = true),
        StickerEntity(id = "stk_5", label = "قهوة الصباح", emoji = "☕", packName = "يومي"),
        StickerEntity(id = "stk_6", label = "مهمة منجزة", emoji = "✅", packName = "عمل"),
        StickerEntity(id = "stk_7", label = "أفاتار سعيد", emoji = "😎", packName = "أفاتار"),
        StickerEntity(id = "stk_8", label = "فكرة رائعة", emoji = "💡", packName = "عمل")
    )

    fun securityAlerts(): List<SecurityAlertEntity> = listOf(
        SecurityAlertEntity(id = "sec_1", title = "تفعيل التحقق المحلي", detail = "تم تشغيل وضع المزامنة دون اتصال عبر Room بنجاح.", severity = "info"),
        SecurityAlertEntity(id = "sec_2", title = "جهاز جديد مرتبط", detail = "تم ربط Chrome (Windows Desktop) كجهاز مرافق.", severity = "warning", timestamp = System.currentTimeMillis() - 3 * 3_600_000L)
    )

    fun threads(): List<GroupThreadEntity> = listOf(
        GroupThreadEntity(id = "thr_1", chatId = "chat_dev_team", title = "ربط Gemini API عبر الخادم", replyCount = 7, lastMessage = "المفتاح محفوظ داخل server/.env فقط"),
        GroupThreadEntity(id = "thr_2", chatId = "chat_dev_team", title = "تطوير واجهة المجتمعات والقنوات", replyCount = 5, lastMessage = "تم الحفاظ على 4 تبويبات رئيسية")
    )

    fun templates(): List<MessageTemplateEntity> = listOf(
        MessageTemplateEntity(id = "tpl_1", title = "رسالة متابعة", body = "مرحباً! حبيت أتابع معك آخر تحديث بخصوص طلبك."),
        MessageTemplateEntity(id = "tpl_2", title = "تأكيد موعد", body = "تم تأكيد موعدنا القادم، بانتظارك!")
    )
}
