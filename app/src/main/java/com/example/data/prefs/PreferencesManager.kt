package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "digital_chat_prefs")

data class UserProfile(
    val id: String = "local_user",
    val displayName: String = "أحمد منصور",
    val username: String = "ahmed_dc",
    val email: String = "ahmed@digitalchat.local",
    val phone: String = "",
    val about: String = "متاح على ديجيتال شات ✨",
    val provider: String = "offline" // local, google, offline
)

data class PrivacyState(
    val lastSeen: String = "contacts", // everyone, contacts, nobody
    val profilePhoto: String = "everyone",
    val aboutPrivacy: String = "everyone",
    val statusPrivacy: String = "contacts",
    val readReceipts: Boolean = true,
    val silenceUnknownCallers: Boolean = true,
    val blockUnknownMessages: Boolean = false,
    val protectIpInCalls: Boolean = true,
    val disableLinkPreviews: Boolean = false,
    val strictAccountSettings: Boolean = false,
    val scamAlertEnabled: Boolean = true,
    val keepChatsArchived: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = "1234",
    val twoStepEnabled: Boolean = false,
    val twoStepPin: String = ""
)

data class AppPrefs(
    val isLoggedIn: Boolean = true,
    val authToken: String = "",
    val user: UserProfile = UserProfile(),
    val serverUrl: String = "http://10.0.2.2:3000",
    val lastSyncSeq: Long = 0L,
    val lastSyncedAt: Long = 0L,
    val themeMode: String = "system", // system, light, dark
    val languageCode: String = "system", // system (auto device), ar, en, fr, ...
    val fontScale: Float = 1.0f,
    val wallpaperIndex: Int = 0,
    val bubbleThemeIndex: Int = 0,
    val privacy: PrivacyState = PrivacyState(),
    val isSeeded: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_USERNAME = stringPreferencesKey("user_username")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_ABOUT = stringPreferencesKey("user_about")
        val USER_PROVIDER = stringPreferencesKey("user_provider")
        val SERVER_URL = stringPreferencesKey("server_url")
        val LAST_SYNC_SEQ = longPreferencesKey("last_sync_seq")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val WALLPAPER_INDEX = intPreferencesKey("wallpaper_index")
        val BUBBLE_THEME_INDEX = intPreferencesKey("bubble_theme_index")
        val LAST_SEEN = stringPreferencesKey("priv_last_seen")
        val PHOTO_PRIVACY = stringPreferencesKey("priv_photo")
        val ABOUT_PRIVACY = stringPreferencesKey("priv_about")
        val STATUS_PRIVACY = stringPreferencesKey("priv_status")
        val READ_RECEIPTS = booleanPreferencesKey("priv_read_receipts")
        val SILENCE_UNKNOWN = booleanPreferencesKey("priv_silence_unknown")
        val BLOCK_UNKNOWN = booleanPreferencesKey("priv_block_unknown")
        val PROTECT_IP = booleanPreferencesKey("priv_protect_ip")
        val DISABLE_PREVIEWS = booleanPreferencesKey("priv_disable_previews")
        val STRICT_MODE = booleanPreferencesKey("priv_strict_mode")
        val SCAM_ALERT = booleanPreferencesKey("priv_scam_alert")
        val KEEP_ARCHIVED = booleanPreferencesKey("keep_archived")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN = stringPreferencesKey("app_lock_pin")
        val TWO_STEP_ENABLED = booleanPreferencesKey("two_step_enabled")
        val TWO_STEP_PIN = stringPreferencesKey("two_step_pin")
        val IS_SEEDED = booleanPreferencesKey("is_seeded")
    }

    val prefsFlow: Flow<AppPrefs> = context.dataStore.data.map { p ->
        AppPrefs(
            isLoggedIn = p[Keys.IS_LOGGED_IN] ?: false,
            authToken = p[Keys.AUTH_TOKEN] ?: "",
            user = UserProfile(
                id = p[Keys.USER_ID] ?: "local_user",
                displayName = p[Keys.USER_NAME] ?: "أحمد منصور",
                username = p[Keys.USER_USERNAME] ?: "ahmed_dc",
                email = p[Keys.USER_EMAIL] ?: "ahmed@digitalchat.local",
                phone = p[Keys.USER_PHONE] ?: "",
                about = p[Keys.USER_ABOUT] ?: "متاح على ديجيتال شات ✨",
                provider = p[Keys.USER_PROVIDER] ?: "offline"
            ),
            serverUrl = p[Keys.SERVER_URL] ?: "http://10.0.2.2:3000",
            lastSyncSeq = p[Keys.LAST_SYNC_SEQ] ?: 0L,
            lastSyncedAt = p[Keys.LAST_SYNCED_AT] ?: 0L,
            themeMode = p[Keys.THEME_MODE] ?: "system",
            languageCode = p[Keys.LANGUAGE_CODE] ?: "system",
            fontScale = p[Keys.FONT_SCALE] ?: 1.0f,
            wallpaperIndex = p[Keys.WALLPAPER_INDEX] ?: 0,
            bubbleThemeIndex = p[Keys.BUBBLE_THEME_INDEX] ?: 0,
            privacy = PrivacyState(
                lastSeen = p[Keys.LAST_SEEN] ?: "contacts",
                profilePhoto = p[Keys.PHOTO_PRIVACY] ?: "everyone",
                aboutPrivacy = p[Keys.ABOUT_PRIVACY] ?: "everyone",
                statusPrivacy = p[Keys.STATUS_PRIVACY] ?: "contacts",
                readReceipts = p[Keys.READ_RECEIPTS] ?: true,
                silenceUnknownCallers = p[Keys.SILENCE_UNKNOWN] ?: true,
                blockUnknownMessages = p[Keys.BLOCK_UNKNOWN] ?: false,
                protectIpInCalls = p[Keys.PROTECT_IP] ?: true,
                disableLinkPreviews = p[Keys.DISABLE_PREVIEWS] ?: false,
                strictAccountSettings = p[Keys.STRICT_MODE] ?: false,
                scamAlertEnabled = p[Keys.SCAM_ALERT] ?: true,
                keepChatsArchived = p[Keys.KEEP_ARCHIVED] ?: true,
                appLockEnabled = p[Keys.APP_LOCK_ENABLED] ?: false,
                appLockPin = p[Keys.APP_LOCK_PIN] ?: "1234",
                twoStepEnabled = p[Keys.TWO_STEP_ENABLED] ?: false,
                twoStepPin = p[Keys.TWO_STEP_PIN] ?: ""
            ),
            isSeeded = p[Keys.IS_SEEDED] ?: false
        )
    }

    suspend fun getSnapshot(): AppPrefs = prefsFlow.first()

    suspend fun saveSession(token: String, user: UserProfile) {
        context.dataStore.edit {
            it[Keys.IS_LOGGED_IN] = true
            it[Keys.AUTH_TOKEN] = token
            it[Keys.USER_ID] = user.id
            it[Keys.USER_NAME] = user.displayName
            it[Keys.USER_USERNAME] = user.username
            it[Keys.USER_EMAIL] = user.email
            it[Keys.USER_PHONE] = user.phone
            it[Keys.USER_ABOUT] = user.about
            it[Keys.USER_PROVIDER] = user.provider
        }
    }

    suspend fun signOut() {
        context.dataStore.edit {
            it[Keys.IS_LOGGED_IN] = false
            it[Keys.AUTH_TOKEN] = ""
        }
    }

    suspend fun setSeeded() {
        context.dataStore.edit { it[Keys.IS_SEEDED] = true }
    }

    suspend fun setServerUrl(url: String) {
        context.dataStore.edit { it[Keys.SERVER_URL] = url.trim().trimEnd('/') }
    }

    suspend fun updateSyncCursor(seq: Long, syncedAt: Long) {
        context.dataStore.edit {
            it[Keys.LAST_SYNC_SEQ] = seq
            it[Keys.LAST_SYNCED_AT] = syncedAt
        }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale }
    }

    suspend fun setWallpaper(index: Int) {
        context.dataStore.edit { it[Keys.WALLPAPER_INDEX] = index }
    }

    suspend fun setBubbleTheme(index: Int) {
        context.dataStore.edit { it[Keys.BUBBLE_THEME_INDEX] = index }
    }

    suspend fun updateProfile(name: String, about: String, phone: String, username: String) {
        context.dataStore.edit {
            it[Keys.USER_NAME] = name
            it[Keys.USER_ABOUT] = about
            it[Keys.USER_PHONE] = phone
            it[Keys.USER_USERNAME] = username.removePrefix("@").trim()
        }
    }

    suspend fun updatePrivacy(transform: (PrivacyState) -> PrivacyState) {
        context.dataStore.edit { p ->
            val current = PrivacyState(
                lastSeen = p[Keys.LAST_SEEN] ?: "contacts",
                profilePhoto = p[Keys.PHOTO_PRIVACY] ?: "everyone",
                aboutPrivacy = p[Keys.ABOUT_PRIVACY] ?: "everyone",
                statusPrivacy = p[Keys.STATUS_PRIVACY] ?: "contacts",
                readReceipts = p[Keys.READ_RECEIPTS] ?: true,
                silenceUnknownCallers = p[Keys.SILENCE_UNKNOWN] ?: true,
                blockUnknownMessages = p[Keys.BLOCK_UNKNOWN] ?: false,
                protectIpInCalls = p[Keys.PROTECT_IP] ?: true,
                disableLinkPreviews = p[Keys.DISABLE_PREVIEWS] ?: false,
                strictAccountSettings = p[Keys.STRICT_MODE] ?: false,
                scamAlertEnabled = p[Keys.SCAM_ALERT] ?: true,
                keepChatsArchived = p[Keys.KEEP_ARCHIVED] ?: true,
                appLockEnabled = p[Keys.APP_LOCK_ENABLED] ?: false,
                appLockPin = p[Keys.APP_LOCK_PIN] ?: "1234",
                twoStepEnabled = p[Keys.TWO_STEP_ENABLED] ?: false,
                twoStepPin = p[Keys.TWO_STEP_PIN] ?: ""
            )
            val next = transform(current)
            p[Keys.LAST_SEEN] = next.lastSeen
            p[Keys.PHOTO_PRIVACY] = next.profilePhoto
            p[Keys.ABOUT_PRIVACY] = next.aboutPrivacy
            p[Keys.STATUS_PRIVACY] = next.statusPrivacy
            p[Keys.READ_RECEIPTS] = next.readReceipts
            p[Keys.SILENCE_UNKNOWN] = next.silenceUnknownCallers
            p[Keys.BLOCK_UNKNOWN] = next.blockUnknownMessages
            p[Keys.PROTECT_IP] = next.protectIpInCalls
            p[Keys.DISABLE_PREVIEWS] = next.disableLinkPreviews
            p[Keys.STRICT_MODE] = next.strictAccountSettings
            p[Keys.SCAM_ALERT] = next.scamAlertEnabled
            p[Keys.KEEP_ARCHIVED] = next.keepChatsArchived
            p[Keys.APP_LOCK_ENABLED] = next.appLockEnabled
            p[Keys.APP_LOCK_PIN] = next.appLockPin
            p[Keys.TWO_STEP_ENABLED] = next.twoStepEnabled
            p[Keys.TWO_STEP_PIN] = next.twoStepPin
        }
    }
}
