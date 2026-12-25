package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ExtendedRepository
import com.example.data.local.AiMessageEntity
import com.example.data.local.BlockedUserEntity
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
import com.example.data.prefs.ExtendedPrefs
import com.example.data.prefs.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExtendedViewModel(
    val extendedRepository: ExtendedRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    val extPrefs: StateFlow<ExtendedPrefs> = extendedRepository.extPrefs.flow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExtendedPrefs())

    val communities: StateFlow<List<CommunityEntity>> = extendedRepository.communities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val broadcasts: StateFlow<List<BroadcastListEntity>> = extendedRepository.broadcasts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val catalog: StateFlow<List<CatalogItemEntity>> = extendedRepository.catalog
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quickReplies: StateFlow<List<QuickReplyEntity>> = extendedRepository.quickReplies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val labels: StateFlow<List<BusinessLabelEntity>> = extendedRepository.labels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val devices: StateFlow<List<LinkedDeviceEntity>> = extendedRepository.devices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stickers: StateFlow<List<StickerEntity>> = extendedRepository.stickers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiMessages: StateFlow<List<AiMessageEntity>> = extendedRepository.aiMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val securityAlerts: StateFlow<List<SecurityAlertEntity>> = extendedRepository.securityAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedUsers: StateFlow<List<BlockedUserEntity>> = extendedRepository.blockedUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<MessageTemplateEntity>> = extendedRepository.templates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiBusy = MutableStateFlow(false)
    val aiBusy: StateFlow<Boolean> = _aiBusy.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _recentSearches = MutableStateFlow(listOf("Design", "Sprint", "Meet", "Invoice"))
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    init {
        viewModelScope.launch {
            extendedRepository.ensureSeeded()
        }
    }

    fun observeThreads(chatId: String) = extendedRepository.observeThreads(chatId)

    fun updateExtPrefs(transform: (ExtendedPrefs) -> ExtendedPrefs) {
        viewModelScope.launch { extendedRepository.extPrefs.update(transform) }
    }

    fun addRecentSearch(q: String) {
        val clean = q.trim()
        if (clean.length < 2) return
        _recentSearches.value = (listOf(clean) + _recentSearches.value.filterNot { it.equals(clean, true) }).take(8)
    }

    fun clearRecentSearches() {
        _recentSearches.value = emptyList()
    }

    // Communities (Unit 8)
    fun createCommunity(name: String, description: String, guidelines: String) {
        viewModelScope.launch { extendedRepository.createCommunity(name, description, guidelines) }
    }

    // Broadcasts (Unit 13)
    fun createBroadcast(name: String, recipients: List<String>) {
        viewModelScope.launch { extendedRepository.createBroadcast(name, recipients) }
    }

    fun markBroadcastSent(item: BroadcastListEntity, message: String) {
        viewModelScope.launch { extendedRepository.updateBroadcastSent(item, message) }
    }

    // Business (Unit 20)
    fun addCatalogItem(name: String, price: Double, description: String) {
        viewModelScope.launch { extendedRepository.addCatalogItem(name, price, description) }
    }

    fun updateCartQty(item: CatalogItemEntity, delta: Int) {
        viewModelScope.launch { extendedRepository.updateCartQty(item, delta) }
    }

    fun addQuickReply(shortcut: String, text: String) {
        viewModelScope.launch { extendedRepository.addQuickReply(shortcut, text) }
    }

    fun addLabel(name: String, colorHex: Long) {
        viewModelScope.launch { extendedRepository.addLabel(name, colorHex) }
    }

    // Linked Devices (Unit 16)
    fun linkDevice(name: String, platform: String) {
        viewModelScope.launch { extendedRepository.linkDevice(name, platform) }
    }

    fun removeDevice(id: String) {
        viewModelScope.launch { extendedRepository.removeDevice(id) }
    }

    fun logoutAllDevices() {
        viewModelScope.launch { extendedRepository.logoutAllDevices() }
    }

    // Stickers (Unit 6)
    fun addSticker(label: String, emoji: String, packName: String, hasEffect: Boolean = false) {
        viewModelScope.launch { extendedRepository.addSticker(label, emoji, packName, hasEffect) }
    }

    fun toggleStickerFavorite(sticker: StickerEntity) {
        viewModelScope.launch { extendedRepository.toggleStickerFavorite(sticker) }
    }

    // Blocked Users (Unit 17)
    fun blockUser(name: String, handle: String) {
        viewModelScope.launch { extendedRepository.blockUser(name, handle) }
    }

    fun unblockUser(id: String) {
        viewModelScope.launch { extendedRepository.unblockUser(id) }
    }

    // Group Threads (Unit 26)
    fun createThread(chatId: String, title: String, initialMsg: String) {
        viewModelScope.launch { extendedRepository.createThread(chatId, title, initialMsg) }
    }

    // Message Templates (Unit 26)
    fun addTemplate(title: String, body: String) {
        viewModelScope.launch { extendedRepository.addTemplate(title, body) }
    }

    fun deleteTemplate(id: String) {
        viewModelScope.launch { extendedRepository.deleteTemplate(id) }
    }

    // Gemini AI via Node.js server proxy (Unit 19 — no API key in APK)
    fun askGemini(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _aiBusy.value = true
            _aiError.value = null
            extendedRepository.askGeminiChat(prompt.trim())
            _aiBusy.value = false
        }
    }

    fun clearAiHistory() {
        viewModelScope.launch {
            extendedRepository.clearAiHistory()
            _aiError.value = null
        }
    }

    fun summarizeChat(
        messages: List<Pair<String, String>>,
        isRestricted: Boolean,
        onResult: (ok: Boolean, text: String) -> Unit
    ) {
        if (isRestricted) {
            onResult(false, "AI blocked in restricted/protected chats.")
            return
        }
        viewModelScope.launch {
            _aiBusy.value = true
            val snap = prefs.getSnapshot()
            val res = extendedRepository.aiClient.summarize(snap.serverUrl, snap.authToken, messages, isRestricted)
            _aiBusy.value = false
            onResult(res.ok, if (res.ok) res.text else res.error)
        }
    }

    fun getSmartReplies(
        lastMessage: String,
        onResult: (ok: Boolean, replies: List<String>, error: String) -> Unit
    ) {
        viewModelScope.launch {
            _aiBusy.value = true
            val snap = prefs.getSnapshot()
            val res = extendedRepository.aiClient.smartReplies(snap.serverUrl, snap.authToken, lastMessage)
            _aiBusy.value = false
            onResult(res.ok, res.suggestions, res.error)
        }
    }

    fun rewriteDraft(
        text: String,
        tone: String,
        onResult: (ok: Boolean, text: String) -> Unit
    ) {
        viewModelScope.launch {
            _aiBusy.value = true
            val snap = prefs.getSnapshot()
            val res = extendedRepository.aiClient.rewrite(snap.serverUrl, snap.authToken, text, tone)
            _aiBusy.value = false
            onResult(res.ok, if (res.ok) res.text else res.error)
        }
    }

    fun translateWithGemini(
        text: String,
        targetLang: String,
        onResult: (ok: Boolean, text: String) -> Unit
    ) {
        viewModelScope.launch {
            _aiBusy.value = true
            val snap = prefs.getSnapshot()
            val res = extendedRepository.aiClient.translate(snap.serverUrl, snap.authToken, text, targetLang)
            _aiBusy.value = false
            onResult(res.ok, if (res.ok) res.text else res.error)
        }
    }

    class Factory(
        private val extendedRepository: ExtendedRepository,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExtendedViewModel(extendedRepository, prefs) as T
        }
    }
}
