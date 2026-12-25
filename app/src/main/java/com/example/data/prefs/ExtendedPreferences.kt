package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.extDataStore: DataStore<Preferences> by preferencesDataStore(name = "digital_chat_ext_prefs")

data class ExtendedPrefs(
    // Unit 1 & 2
    val usernameKey: String = "",
    val passkeyEnabled: Boolean = false,
    val activeAccountSlot: Int = 0, // 0 Personal, 1 Secondary
    val secondaryAccountName: String = "حساب العمل",
    val avatarStyle: String = "😊|0xFF00A884|Classic",
    // Unit 14 Notifications
    val notifTone: String = "Digital Chime",
    val notifVibrate: Boolean = true,
    val notifPopups: Boolean = true,
    val notifMuteAllMentions: Boolean = false,
    val notifHighlightsOnly: Boolean = false,
    val notifChannelMutedDefault: Boolean = true,
    // Unit 17 Proxy
    val proxyEnabled: Boolean = false,
    val proxyHost: String = "",
    // Unit 18 Backup & Storage
    val backupSchedule: String = "weekly", // off, daily, weekly, monthly
    val backupWifiOnly: Boolean = true,
    val backupEncrypted: Boolean = true,
    val backupIncludeVideo: Boolean = false,
    val autoDownloadWifi: Boolean = true,
    val autoDownloadMobile: Boolean = false,
    val mediaVisibility: Boolean = true,
    // Unit 19 AI Privacy
    val aiEnabled: Boolean = true,
    val aiAllowInChats: Boolean = true,
    // Unit 20 Business
    val businessMode: Boolean = false,
    val businessCategory: String = "Software & Apps",
    val businessGreeting: String = "أهلاً بك! يسعدنا تواصلك معنا، سنرد عليك خلال دقائق.",
    val businessAway: String = "نحن حالياً خارج أوقات العمل، سنعود قريباً.",
    val businessGreetingEnabled: Boolean = true,
    val businessAwayEnabled: Boolean = false,
    val businessHours: String = "Sun–Thu 09:00–18:00",
    val businessVerified: Boolean = false,
    // Unit 21 Plus
    val plusActive: Boolean = false,
    val plusFocusSchedule: Boolean = false,
    val plusFocusWindow: String = "22:00 – 07:00",
    val plusAppIconStyle: String = "Emerald Classic",
    val plusFavoriteReactions: String = "❤️,👍,🔥,😂,😮,🙏",
    val plusMaxPinned: Int = 3,
    // Unit 22 Parental Controls
    val parentalEnabled: Boolean = false,
    val parentalPin: String = "1234",
    val parentalTeenHandle: String = "",
    val parentalGroupAlerts: Boolean = true,
    val parentalAiLimit: String = "13+",
    // Unit 23 Localization & Accessibility
    val useHijriDate: Boolean = false,
    val useArabicNumerals: Boolean = false,
    val use24HourTime: Boolean = true,
    val highContrast: Boolean = false,
    val reduceMotion: Boolean = false,
    // Seeding
    val extSeeded: Boolean = false
)

class ExtendedPreferences(private val context: Context) {
    private object K {
        val USERNAME_KEY = stringPreferencesKey("username_key")
        val PASSKEY = booleanPreferencesKey("passkey_enabled")
        val ACCOUNT_SLOT = stringPreferencesKey("account_slot")
        val SECONDARY_NAME = stringPreferencesKey("secondary_name")
        val AVATAR_STYLE = stringPreferencesKey("avatar_style")
        val NOTIF_TONE = stringPreferencesKey("notif_tone")
        val NOTIF_VIBRATE = booleanPreferencesKey("notif_vibrate")
        val NOTIF_POPUPS = booleanPreferencesKey("notif_popups")
        val NOTIF_MUTE_ALL = booleanPreferencesKey("notif_mute_all")
        val NOTIF_HIGHLIGHTS = booleanPreferencesKey("notif_highlights")
        val PROXY_ENABLED = booleanPreferencesKey("proxy_enabled")
        val PROXY_HOST = stringPreferencesKey("proxy_host")
        val BKP_SCHED = stringPreferencesKey("bkp_sched")
        val BKP_WIFI = booleanPreferencesKey("bkp_wifi")
        val BKP_ENC = booleanPreferencesKey("bkp_enc")
        val BKP_VIDEO = booleanPreferencesKey("bkp_video")
        val DL_WIFI = booleanPreferencesKey("dl_wifi")
        val DL_MOBILE = booleanPreferencesKey("dl_mobile")
        val MEDIA_VIS = booleanPreferencesKey("media_vis")
        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
        val AI_CHATS = booleanPreferencesKey("ai_chats")
        val BIZ_MODE = booleanPreferencesKey("biz_mode")
        val BIZ_CAT = stringPreferencesKey("biz_cat")
        val BIZ_GREET = stringPreferencesKey("biz_greet")
        val BIZ_AWAY = stringPreferencesKey("biz_away")
        val BIZ_GREET_ON = booleanPreferencesKey("biz_greet_on")
        val BIZ_AWAY_ON = booleanPreferencesKey("biz_away_on")
        val BIZ_HOURS = stringPreferencesKey("biz_hours")
        val BIZ_VERIFIED = booleanPreferencesKey("biz_verified")
        val PLUS_ACTIVE = booleanPreferencesKey("plus_active")
        val PLUS_FOCUS = booleanPreferencesKey("plus_focus")
        val PLUS_WINDOW = stringPreferencesKey("plus_window")
        val PLUS_ICON = stringPreferencesKey("plus_icon")
        val PLUS_REACTIONS = stringPreferencesKey("plus_reactions")
        val PAR_ENABLED = booleanPreferencesKey("par_enabled")
        val PAR_PIN = stringPreferencesKey("par_pin")
        val PAR_TEEN = stringPreferencesKey("par_teen")
        val PAR_ALERTS = booleanPreferencesKey("par_alerts")
        val PAR_AI = stringPreferencesKey("par_ai")
        val HIJRI = booleanPreferencesKey("hijri")
        val AR_NUM = booleanPreferencesKey("ar_num")
        val USE_24H = booleanPreferencesKey("use_24h")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val EXT_SEEDED = booleanPreferencesKey("ext_seeded")
    }

    val flow: Flow<ExtendedPrefs> = context.extDataStore.data.map { p ->
        val plus = p[K.PLUS_ACTIVE] ?: false
        ExtendedPrefs(
            usernameKey = p[K.USERNAME_KEY] ?: "",
            passkeyEnabled = p[K.PASSKEY] ?: false,
            activeAccountSlot = p[K.ACCOUNT_SLOT]?.toIntOrNull() ?: 0,
            secondaryAccountName = p[K.SECONDARY_NAME] ?: "حساب العمل",
            avatarStyle = p[K.AVATAR_STYLE] ?: "😊|0xFF00A884|Classic",
            notifTone = p[K.NOTIF_TONE] ?: "Digital Chime",
            notifVibrate = p[K.NOTIF_VIBRATE] ?: true,
            notifPopups = p[K.NOTIF_POPUPS] ?: true,
            notifMuteAllMentions = p[K.NOTIF_MUTE_ALL] ?: false,
            notifHighlightsOnly = p[K.NOTIF_HIGHLIGHTS] ?: false,
            proxyEnabled = p[K.PROXY_ENABLED] ?: false,
            proxyHost = p[K.PROXY_HOST] ?: "",
            backupSchedule = p[K.BKP_SCHED] ?: "weekly",
            backupWifiOnly = p[K.BKP_WIFI] ?: true,
            backupEncrypted = p[K.BKP_ENC] ?: true,
            backupIncludeVideo = p[K.BKP_VIDEO] ?: false,
            autoDownloadWifi = p[K.DL_WIFI] ?: true,
            autoDownloadMobile = p[K.DL_MOBILE] ?: false,
            mediaVisibility = p[K.MEDIA_VIS] ?: true,
            aiEnabled = p[K.AI_ENABLED] ?: true,
            aiAllowInChats = p[K.AI_CHATS] ?: true,
            businessMode = p[K.BIZ_MODE] ?: false,
            businessCategory = p[K.BIZ_CAT] ?: "Software & Apps",
            businessGreeting = p[K.BIZ_GREET] ?: "أهلاً بك! يسعدنا تواصلك معنا، سنرد عليك خلال دقائق.",
            businessAway = p[K.BIZ_AWAY] ?: "نحن حالياً خارج أوقات العمل، سنعود قريباً.",
            businessGreetingEnabled = p[K.BIZ_GREET_ON] ?: true,
            businessAwayEnabled = p[K.BIZ_AWAY_ON] ?: false,
            businessHours = p[K.BIZ_HOURS] ?: "Sun–Thu 09:00–18:00",
            businessVerified = p[K.BIZ_VERIFIED] ?: false,
            plusActive = plus,
            plusFocusSchedule = p[K.PLUS_FOCUS] ?: false,
            plusFocusWindow = p[K.PLUS_WINDOW] ?: "22:00 – 07:00",
            plusAppIconStyle = p[K.PLUS_ICON] ?: "Emerald Classic",
            plusFavoriteReactions = p[K.PLUS_REACTIONS] ?: "❤️,👍,🔥,😂,😮,🙏",
            plusMaxPinned = if (plus) 20 else 3,
            parentalEnabled = p[K.PAR_ENABLED] ?: false,
            parentalPin = p[K.PAR_PIN] ?: "1234",
            parentalTeenHandle = p[K.PAR_TEEN] ?: "",
            parentalGroupAlerts = p[K.PAR_ALERTS] ?: true,
            parentalAiLimit = p[K.PAR_AI] ?: "13+",
            useHijriDate = p[K.HIJRI] ?: false,
            useArabicNumerals = p[K.AR_NUM] ?: false,
            use24HourTime = p[K.USE_24H] ?: true,
            highContrast = p[K.HIGH_CONTRAST] ?: false,
            reduceMotion = p[K.REDUCE_MOTION] ?: false,
            extSeeded = p[K.EXT_SEEDED] ?: false
        )
    }

    suspend fun update(transform: (ExtendedPrefs) -> ExtendedPrefs) {
        context.extDataStore.edit { p ->
            val plusNow = p[K.PLUS_ACTIVE] ?: false
            val cur = ExtendedPrefs(
                usernameKey = p[K.USERNAME_KEY] ?: "",
                passkeyEnabled = p[K.PASSKEY] ?: false,
                activeAccountSlot = p[K.ACCOUNT_SLOT]?.toIntOrNull() ?: 0,
                secondaryAccountName = p[K.SECONDARY_NAME] ?: "حساب العمل",
                avatarStyle = p[K.AVATAR_STYLE] ?: "😊|0xFF00A884|Classic",
                notifTone = p[K.NOTIF_TONE] ?: "Digital Chime",
                notifVibrate = p[K.NOTIF_VIBRATE] ?: true,
                notifPopups = p[K.NOTIF_POPUPS] ?: true,
                notifMuteAllMentions = p[K.NOTIF_MUTE_ALL] ?: false,
                notifHighlightsOnly = p[K.NOTIF_HIGHLIGHTS] ?: false,
                proxyEnabled = p[K.PROXY_ENABLED] ?: false,
                proxyHost = p[K.PROXY_HOST] ?: "",
                backupSchedule = p[K.BKP_SCHED] ?: "weekly",
                backupWifiOnly = p[K.BKP_WIFI] ?: true,
                backupEncrypted = p[K.BKP_ENC] ?: true,
                backupIncludeVideo = p[K.BKP_VIDEO] ?: false,
                autoDownloadWifi = p[K.DL_WIFI] ?: true,
                autoDownloadMobile = p[K.DL_MOBILE] ?: false,
                mediaVisibility = p[K.MEDIA_VIS] ?: true,
                aiEnabled = p[K.AI_ENABLED] ?: true,
                aiAllowInChats = p[K.AI_CHATS] ?: true,
                businessMode = p[K.BIZ_MODE] ?: false,
                businessCategory = p[K.BIZ_CAT] ?: "Software & Apps",
                businessGreeting = p[K.BIZ_GREET] ?: "أهلاً بك! يسعدنا تواصلك معنا، سنرد عليك خلال دقائق.",
                businessAway = p[K.BIZ_AWAY] ?: "نحن حالياً خارج أوقات العمل، سنعود قريباً.",
                businessGreetingEnabled = p[K.BIZ_GREET_ON] ?: true,
                businessAwayEnabled = p[K.BIZ_AWAY_ON] ?: false,
                businessHours = p[K.BIZ_HOURS] ?: "Sun–Thu 09:00–18:00",
                businessVerified = p[K.BIZ_VERIFIED] ?: false,
                plusActive = plusNow,
                plusFocusSchedule = p[K.PLUS_FOCUS] ?: false,
                plusFocusWindow = p[K.PLUS_WINDOW] ?: "22:00 – 07:00",
                plusAppIconStyle = p[K.PLUS_ICON] ?: "Emerald Classic",
                plusFavoriteReactions = p[K.PLUS_REACTIONS] ?: "❤️,👍,🔥,😂,😮,🙏",
                plusMaxPinned = if (plusNow) 20 else 3,
                parentalEnabled = p[K.PAR_ENABLED] ?: false,
                parentalPin = p[K.PAR_PIN] ?: "1234",
                parentalTeenHandle = p[K.PAR_TEEN] ?: "",
                parentalGroupAlerts = p[K.PAR_ALERTS] ?: true,
                parentalAiLimit = p[K.PAR_AI] ?: "13+",
                useHijriDate = p[K.HIJRI] ?: false,
                useArabicNumerals = p[K.AR_NUM] ?: false,
                use24HourTime = p[K.USE_24H] ?: true,
                highContrast = p[K.HIGH_CONTRAST] ?: false,
                reduceMotion = p[K.REDUCE_MOTION] ?: false,
                extSeeded = p[K.EXT_SEEDED] ?: false
            )
            val n = transform(cur)
            p[K.USERNAME_KEY] = n.usernameKey
            p[K.PASSKEY] = n.passkeyEnabled
            p[K.ACCOUNT_SLOT] = n.activeAccountSlot.toString()
            p[K.SECONDARY_NAME] = n.secondaryAccountName
            p[K.AVATAR_STYLE] = n.avatarStyle
            p[K.NOTIF_TONE] = n.notifTone
            p[K.NOTIF_VIBRATE] = n.notifVibrate
            p[K.NOTIF_POPUPS] = n.notifPopups
            p[K.NOTIF_MUTE_ALL] = n.notifMuteAllMentions
            p[K.NOTIF_HIGHLIGHTS] = n.notifHighlightsOnly
            p[K.PROXY_ENABLED] = n.proxyEnabled
            p[K.PROXY_HOST] = n.proxyHost
            p[K.BKP_SCHED] = n.backupSchedule
            p[K.BKP_WIFI] = n.backupWifiOnly
            p[K.BKP_ENC] = n.backupEncrypted
            p[K.BKP_VIDEO] = n.backupIncludeVideo
            p[K.DL_WIFI] = n.autoDownloadWifi
            p[K.DL_MOBILE] = n.autoDownloadMobile
            p[K.MEDIA_VIS] = n.mediaVisibility
            p[K.AI_ENABLED] = n.aiEnabled
            p[K.AI_CHATS] = n.aiAllowInChats
            p[K.BIZ_MODE] = n.businessMode
            p[K.BIZ_CAT] = n.businessCategory
            p[K.BIZ_GREET] = n.businessGreeting
            p[K.BIZ_AWAY] = n.businessAway
            p[K.BIZ_GREET_ON] = n.businessGreetingEnabled
            p[K.BIZ_AWAY_ON] = n.businessAwayEnabled
            p[K.BIZ_HOURS] = n.businessHours
            p[K.BIZ_VERIFIED] = n.businessVerified
            p[K.PLUS_ACTIVE] = n.plusActive
            p[K.PLUS_FOCUS] = n.plusFocusSchedule
            p[K.PLUS_WINDOW] = n.plusFocusWindow
            p[K.PLUS_ICON] = n.plusAppIconStyle
            p[K.PLUS_REACTIONS] = n.plusFavoriteReactions
            p[K.PAR_ENABLED] = n.parentalEnabled
            p[K.PAR_PIN] = n.parentalPin
            p[K.PAR_TEEN] = n.parentalTeenHandle
            p[K.PAR_ALERTS] = n.parentalGroupAlerts
            p[K.PAR_AI] = n.parentalAiLimit
            p[K.HIJRI] = n.useHijriDate
            p[K.AR_NUM] = n.useArabicNumerals
            p[K.USE_24H] = n.use24HourTime
            p[K.HIGH_CONTRAST] = n.highContrast
            p[K.REDUCE_MOTION] = n.reduceMotion
            p[K.EXT_SEEDED] = n.extSeeded
        }
    }
}
