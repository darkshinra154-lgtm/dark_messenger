package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ChatRepository
import com.example.data.local.CallEntity
import com.example.data.local.ChannelEntity
import com.example.data.local.ChannelPostEntity
import com.example.data.local.ChatEntity
import com.example.data.local.CustomListEntity
import com.example.data.local.MessageEntity
import com.example.data.local.OutboxActionEntity
import com.example.data.local.StatusEntity
import com.example.data.prefs.AppPrefs
import com.example.data.prefs.PrivacyState
import com.example.data.sync.SyncUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveCallUi(
    val contactName: String,
    val initials: String,
    val avatarColorIndex: Int,
    val isVideo: Boolean,
    val isGroup: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeaker: Boolean = false,
    val isVideoOff: Boolean = false,
    val isNoiseCancel: Boolean = true,
    val isHandRaised: Boolean = false,
    val waitingRoomCount: Int = 1,
    val callLinkCode: String = "",
    val startedAt: Long = System.currentTimeMillis()
)

data class AuthUiState(
    val isBusy: Boolean = false,
    val error: String = "",
    val notice: String = ""
)

class MainViewModel(val repository: ChatRepository) : ViewModel() {
    val prefs: StateFlow<AppPrefs> = repository.prefs.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPrefs(isLoggedIn = true))

    val syncState: StateFlow<SyncUiState> = repository.syncManager.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SyncUiState())

    val chats: StateFlow<List<ChatEntity>> = repository.chats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statuses: StateFlow<List<StatusEntity>> = repository.statuses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val channels: StateFlow<List<ChannelEntity>> = repository.channels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calls: StateFlow<List<CallEntity>> = repository.calls
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customLists: StateFlow<List<CustomListEntity>> = repository.customLists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val starredMessages: StateFlow<List<MessageEntity>> = repository.starredMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scheduledMessages: StateFlow<List<MessageEntity>> = repository.scheduledMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val outboxActions: StateFlow<List<OutboxActionEntity>> = repository.outboxActions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _authUi = MutableStateFlow(AuthUiState())
    val authUi: StateFlow<AuthUiState> = _authUi.asStateFlow()

    private val _activeCall = MutableStateFlow<ActiveCallUi?>(null)
    val activeCall: StateFlow<ActiveCallUi?> = _activeCall.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _lockedUnlockedSession = MutableStateFlow(false)
    val lockedUnlockedSession: StateFlow<Boolean> = _lockedUnlockedSession.asStateFlow()

    private val _appUnlockedSession = MutableStateFlow(false)
    val appUnlockedSession: StateFlow<Boolean> = _appUnlockedSession.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            // Start user seamlessly into populated app for instant preview; they can Sign Out to test Passport Auth screen
            val snap = repository.prefs.getSnapshot()
            if (!snap.isLoggedIn && snap.authToken.isBlank()) {
                repository.signInOffline(
                    displayName = snap.user.displayName,
                    email = snap.user.email,
                    username = snap.user.username,
                    phone = snap.user.phone,
                    provider = "offline"
                )
            }
        }
    }

    fun observeMessages(chatId: String) = repository.observeMessages(chatId)
    fun observeChannelPosts(channelId: String) = repository.observeChannelPosts(channelId)

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun unlockAppSession() {
        _appUnlockedSession.value = true
    }

    fun unlockLockedChatsSession() {
        _lockedUnlockedSession.value = true
    }

    fun relockChatsSession() {
        _lockedUnlockedSession.value = false
    }

    // ================= AUTH (Passport.js + Optional Phone + Offline Mode) =================
    fun loginWithPassport(email: String, password: String) {
        viewModelScope.launch {
            _authUi.value = AuthUiState(isBusy = true)
            val snap = repository.prefs.getSnapshot()
            val res = repository.api.login(snap.serverUrl, email.trim(), password)
            if (res.ok && res.user != null) {
                repository.prefs.saveSession(res.token, res.user)
                repository.ensureSeeded()
                repository.syncManager.triggerSyncNow()
                _authUi.value = AuthUiState()
            } else {
                _authUi.value = AuthUiState(
                    error = res.error.ifBlank { "Server unreachable — use Offline Mode or start Node.js server." }
                )
            }
        }
    }

    fun registerWithPassport(
        displayName: String,
        email: String,
        password: String,
        username: String,
        phoneOptional: String
    ) {
        viewModelScope.launch {
            _authUi.value = AuthUiState(isBusy = true)
            val snap = repository.prefs.getSnapshot()
            val res = repository.api.register(
                snap.serverUrl, displayName.trim(), email.trim(), password, username.trim(), phoneOptional.trim()
            )
            if (res.ok && res.user != null) {
                repository.prefs.saveSession(res.token, res.user)
                repository.ensureSeeded()
                repository.syncManager.triggerSyncNow()
                _authUi.value = AuthUiState()
            } else {
                _authUi.value = AuthUiState(
                    error = res.error.ifBlank { "Could not reach server — you can enter in Offline Local Mode." }
                )
            }
        }
    }

    fun continueOffline(displayName: String, email: String, username: String, phoneOptional: String, provider: String = "offline") {
        viewModelScope.launch {
            repository.signInOffline(displayName, email, username, phoneOptional, provider)
            _authUi.value = AuthUiState()
        }
    }

    fun clearAuthMessages() {
        _authUi.value = AuthUiState()
    }

    fun signOut() {
        viewModelScope.launch {
            repository.prefs.signOut()
        }
    }

    // ================= SYNC & SERVER =================
    fun triggerSyncNow() = repository.syncManager.triggerSyncNow()

    fun saveServerUrl(url: String) {
        viewModelScope.launch {
            repository.prefs.setServerUrl(url)
            repository.syncManager.triggerSyncNow()
        }
    }

    fun exportBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportLocalBackupJson()
            onReady(json)
        }
    }

    // ================= PREFERENCES =================
    fun setThemeMode(mode: String) {
        viewModelScope.launch { repository.prefs.setThemeMode(mode) }
    }

    fun setLanguageCode(code: String) {
        viewModelScope.launch { repository.prefs.setLanguageCode(code) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { repository.prefs.setFontScale(scale) }
    }

    fun setWallpaper(index: Int) {
        viewModelScope.launch { repository.prefs.setWallpaper(index) }
    }

    fun setBubbleTheme(index: Int) {
        viewModelScope.launch { repository.prefs.setBubbleTheme(index) }
    }

    fun updateProfile(name: String, about: String, phone: String, username: String) {
        viewModelScope.launch { repository.prefs.updateProfile(name, about, phone, username) }
    }

    fun updatePrivacy(transform: (PrivacyState) -> PrivacyState) {
        viewModelScope.launch { repository.prefs.updatePrivacy(transform) }
    }

    // ================= CHATS & MESSAGES =================
    fun sendMessage(
        chatId: String,
        body: String,
        type: String = "text",
        extraData: String = "",
        replyToId: String = "",
        replyPreview: String = "",
        isViewOnce: Boolean = false,
        scheduledAt: Long = 0L,
        isForwarded: Boolean = false
    ) {
        viewModelScope.launch {
            repository.sendMessage(
                chatId, body, type, extraData, replyToId, replyPreview, isViewOnce, scheduledAt, isForwarded
            )
        }
    }

    fun editMessage(messageId: String, newBody: String) {
        viewModelScope.launch { repository.editMessage(messageId, newBody) }
    }

    fun deleteMessage(messageId: String, forAll: Boolean) {
        viewModelScope.launch { repository.deleteMessage(messageId, forAll) }
    }

    fun toggleReaction(messageId: String, emoji: String) {
        viewModelScope.launch { repository.toggleReaction(messageId, emoji) }
    }

    fun toggleStar(messageId: String) {
        viewModelScope.launch { repository.toggleStar(messageId) }
    }

    fun togglePinMessage(messageId: String) {
        viewModelScope.launch { repository.togglePinMessage(messageId) }
    }

    fun toggleKeepMessage(messageId: String) {
        viewModelScope.launch { repository.toggleKeepMessage(messageId) }
    }

    fun markViewOnceOpened(messageId: String) {
        viewModelScope.launch { repository.markViewOnceOpened(messageId) }
    }

    fun votePoll(messageId: String, optionId: String) {
        viewModelScope.launch { repository.votePoll(messageId, optionId) }
    }

    fun rsvpEvent(messageId: String, choice: String) {
        viewModelScope.launch { repository.rsvpEvent(messageId, choice) }
    }

    fun translateMessage(messageId: String, sampleTranslation: String) {
        viewModelScope.launch {
            val msg = repository.db.messageDao().getById(messageId) ?: return@launch
            val next = if (msg.translatedBody.isBlank()) sampleTranslation else ""
            repository.db.messageDao().upsert(msg.copy(translatedBody = next))
        }
    }

    fun updateChat(chatId: String, transform: (ChatEntity) -> ChatEntity) {
        viewModelScope.launch { repository.updateChat(chatId, transform) }
    }

    fun clearChat(chatId: String, keepStarred: Boolean) {
        viewModelScope.launch {
            if (keepStarred) repository.db.messageDao().clearChatKeepStarred(chatId)
            else repository.db.messageDao().clearChatAll(chatId)
            repository.updateChat(chatId) { it.copy(lastMessageText = "", unreadCount = 0) }
        }
    }

    fun createChat(title: String, isGroup: Boolean, description: String = "", memberCount: Int = 2, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val chat = repository.createChat(title, isGroup, description, memberCount)
            onCreated(chat.id)
        }
    }

    fun createCustomList(name: String, emoji: String = "📌") {
        viewModelScope.launch { repository.createCustomList(name, emoji) }
    }

    // ================= STATUSES & CHANNELS =================
    fun postStatus(text: String, bgColorHex: Long, isGroup: Boolean = false, groupName: String = "") {
        viewModelScope.launch { repository.postStatus(text, bgColorHex, isGroup, groupName) }
    }

    fun toggleStatusLike(status: StatusEntity) {
        viewModelScope.launch { repository.toggleStatusLike(status) }
    }

    fun markStatusViewed(status: StatusEntity) {
        viewModelScope.launch { repository.markStatusViewed(status) }
    }

    fun toggleFollowChannel(channel: ChannelEntity) {
        viewModelScope.launch { repository.toggleFollowChannel(channel) }
    }

    fun toggleMuteChannel(channel: ChannelEntity) {
        viewModelScope.launch { repository.toggleMuteChannel(channel) }
    }

    fun createChannel(name: String, description: String) {
        viewModelScope.launch { repository.createChannel(name, description) }
    }

    fun addChannelPost(channel: ChannelEntity, text: String) {
        viewModelScope.launch { repository.addChannelPost(channel, text) }
    }

    fun reactChannelPost(post: ChannelPostEntity, emoji: String) {
        viewModelScope.launch {
            val map = linkedMapOf<String, Int>()
            post.reactions.split("|").filter { it.contains(":") }.forEach {
                val p = it.split(":")
                map[p[0]] = p.getOrNull(1)?.toIntOrNull() ?: 1
            }
            val nextMine = if (post.myReaction == emoji) "" else emoji
            if (post.myReaction.isNotBlank()) {
                val old = (map[post.myReaction] ?: 1) - 1
                if (old <= 0) map.remove(post.myReaction) else map[post.myReaction] = old
            }
            if (nextMine.isNotBlank()) {
                map[nextMine] = (map[nextMine] ?: 0) + 1
            }
            repository.db.channelDao().upsertPost(
                post.copy(
                    reactions = map.entries.joinToString("|") { "${it.key}:${it.value}" },
                    myReaction = nextMine
                )
            )
        }
    }

    // ================= CALLS =================
    fun startCall(contactName: String, initials: String, colorIndex: Int, isVideo: Boolean, isGroup: Boolean = false, linkCode: String = "") {
        _activeCall.value = ActiveCallUi(
            contactName = contactName,
            initials = initials,
            avatarColorIndex = colorIndex,
            isVideo = isVideo,
            isGroup = isGroup,
            callLinkCode = linkCode
        )
    }

    fun updateActiveCall(transform: (ActiveCallUi) -> ActiveCallUi) {
        _activeCall.update { current -> current?.let(transform) }
    }

    fun endActiveCall() {
        val call = _activeCall.value ?: return
        val duration = ((System.currentTimeMillis() - call.startedAt) / 1000L).toInt().coerceAtLeast(1)
        _activeCall.value = null
        viewModelScope.launch {
            repository.recordCall(call.contactName, call.isVideo, duration, isGroup = call.isGroup)
        }
    }

    class Factory(private val repository: ChatRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
