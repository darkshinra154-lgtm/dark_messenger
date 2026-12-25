package com.example.data.sync

import com.example.data.local.AppDatabase
import com.example.data.local.ChatEntity
import com.example.data.local.MessageEntity
import com.example.data.local.StatusEntity
import com.example.data.prefs.PreferencesManager
import com.example.data.remote.DigitalChatApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject

enum class SyncConnectionState {
    OFFLINE,
    CONNECTING,
    SYNCING,
    SYNCED
}

data class SyncUiState(
    val connectionState: SyncConnectionState = SyncConnectionState.OFFLINE,
    val serverUrl: String = "http://10.0.2.2:3000",
    val pendingCount: Int = 0,
    val lastSyncedAt: Long = 0L,
    val lastSeq: Long = 0L,
    val googleOAuthConfigured: Boolean = false,
    val onlineUsersCount: Int = 0,
    val lastError: String = ""
)

/**
 * WhatsApp-style Offline-First Sync Manager.
 * - Keeps all chats/messages working locally from Room even when Node.js server is down.
 * - Automatically detects when the Node.js server comes online.
 * - Pushes queued Outbox mutations idempotently by clientId, then pulls deltas since lastSeq.
 * - Maintains WebSocket for real-time incoming messages while online.
 */
class SyncManager(
    private val db: AppDatabase,
    private val prefs: PreferencesManager,
    private val api: DigitalChatApi
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var webSocket: WebSocket? = null
    private var isSyncingNow = false

    private val _state = MutableStateFlow(SyncUiState())
    val state: StateFlow<SyncUiState> = _state.asStateFlow()

    init {
        scope.launch {
            db.outboxDao().observeCount().collect { count ->
                _state.update { it.copy(pendingCount = count) }
            }
        }
        scope.launch {
            prefs.prefsFlow.collect { p ->
                _state.update {
                    it.copy(
                        serverUrl = p.serverUrl,
                        lastSyncedAt = p.lastSyncedAt,
                        lastSeq = p.lastSyncSeq
                    )
                }
            }
        }
        // Smart background probe loop: retries gracefully when server is offline
        scope.launch {
            while (isActive) {
                runSyncCycle(manual = false)
                val waitMs = if (_state.value.connectionState == SyncConnectionState.SYNCED) 25_000L else 12_000L
                delay(waitMs)
            }
        }
    }

    fun triggerSyncNow() {
        scope.launch { runSyncCycle(manual = true) }
    }

    suspend fun runSyncCycle(manual: Boolean = false) {
        if (isSyncingNow) return
        isSyncingNow = true
        try {
            val snap = prefs.getSnapshot()
            if (manual) {
                _state.update { it.copy(connectionState = SyncConnectionState.CONNECTING, lastError = "") }
            }
            val health = api.healthCheck(snap.serverUrl)
            if (!health.ok) {
                disconnectWebSocket()
                _state.update {
                    it.copy(
                        connectionState = SyncConnectionState.OFFLINE,
                        serverUrl = snap.serverUrl,
                        lastError = ""
                    )
                }
                return
            }

            _state.update {
                it.copy(
                    googleOAuthConfigured = health.googleOAuthConfigured,
                    onlineUsersCount = health.onlineUsersCount
                )
            }

            // If user hasn't signed in against Node.js JWT yet, keep working locally with health visible
            if (snap.authToken.isBlank()) {
                _state.update {
                    it.copy(
                        connectionState = SyncConnectionState.SYNCED,
                        lastSyncedAt = System.currentTimeMillis(),
                        lastSeq = health.latestSeq
                    )
                }
                return
            }

            _state.update { it.copy(connectionState = SyncConnectionState.SYNCING) }

            // 1. Push queued Outbox actions
            val pending = db.outboxDao().getPendingOnce()
            var cursorSeq = snap.lastSyncSeq
            if (pending.isNotEmpty()) {
                val pushRes = api.pushOutbox(snap.serverUrl, snap.authToken, pending)
                if (pushRes.ok) {
                    pushRes.ackedActionIds.forEach { db.outboxDao().deleteById(it) }
                    pushRes.syncedClientIds.forEach { (clientId, seq) ->
                        db.messageDao().markSynced(clientId, "SENT", seq)
                    }
                    if (pushRes.latestSeq > cursorSeq) cursorSeq = pushRes.latestSeq
                }
            }

            // 2. Pull remote deltas since cursorSeq
            val pullRes = api.pullDelta(snap.serverUrl, snap.authToken, snap.lastSyncSeq)
            if (pullRes.ok && pullRes.json != null) {
                applyServerDeltas(pullRes.json, snap.user.id)
                if (pullRes.latestSeq > cursorSeq) cursorSeq = pullRes.latestSeq
                val now = System.currentTimeMillis()
                prefs.updateSyncCursor(cursorSeq, now)
                _state.update {
                    it.copy(
                        connectionState = SyncConnectionState.SYNCED,
                        lastSeq = cursorSeq,
                        lastSyncedAt = now,
                        lastError = ""
                    )
                }
                ensureWebSocketConnected(snap.serverUrl, snap.authToken, snap.user.id)
            } else {
                _state.update {
                    it.copy(
                        connectionState = SyncConnectionState.OFFLINE,
                        lastError = pullRes.error
                    )
                }
            }
        } finally {
            isSyncingNow = false
        }
    }

    private suspend fun applyServerDeltas(root: JSONObject, myUserId: String) {
        val chatsArr = root.optJSONArray("chats") ?: JSONArray()
        for (i in 0 until chatsArr.length()) {
            val c = chatsArr.getJSONObject(i)
            val id = c.optString("id")
            if (id.isBlank()) continue
            val existing = db.chatDao().getById(id)
            db.chatDao().upsert(
                (existing ?: ChatEntity(id = id, title = c.optString("title", "Chat"))).copy(
                    title = c.optString("title", existing?.title ?: "Chat"),
                    type = c.optString("type", existing?.type ?: "direct"),
                    lastMessageText = c.optString("lastMessageText", existing?.lastMessageText ?: ""),
                    lastMessageTime = c.optLong("lastMessageAt", existing?.lastMessageTime ?: System.currentTimeMillis()),
                    serverSeq = c.optLong("seq", 0L)
                )
            )
        }

        val msgsArr = root.optJSONArray("messages") ?: JSONArray()
        for (i in 0 until msgsArr.length()) {
            val m = msgsArr.getJSONObject(i)
            val clientId = m.optString("clientId", m.optString("id"))
            val existing = db.messageDao().getByClientId(clientId)
            val senderId = m.optString("senderId")
            val isFromMe = senderId == myUserId
            db.messageDao().upsert(
                MessageEntity(
                    id = existing?.id ?: m.optString("id", clientId),
                    clientId = clientId,
                    chatId = m.optString("chatId"),
                    senderId = senderId,
                    senderName = m.optString("senderName", existing?.senderName ?: ""),
                    isFromMe = isFromMe,
                    type = m.optString("type", "text"),
                    body = m.optString("body"),
                    replyToId = m.optString("replyToId", ""),
                    replyPreview = m.optString("replyPreview", ""),
                    isEdited = !m.isNull("editedAt") && m.optLong("editedAt", 0L) > 0L,
                    isDeletedForAll = m.optBoolean("deletedForAll", false),
                    isViewOnce = m.optBoolean("viewOnce", false),
                    status = if (isFromMe) "DELIVERED" else "READ",
                    createdAt = m.optLong("createdAt", System.currentTimeMillis()),
                    serverSeq = m.optLong("seq", 0L)
                )
            )
        }

        val statusArr = root.optJSONArray("statuses") ?: JSONArray()
        for (i in 0 until statusArr.length()) {
            val s = statusArr.getJSONObject(i)
            val uid = s.optString("userId")
            db.statusDao().upsert(
                StatusEntity(
                    id = s.optString("id"),
                    userId = uid,
                    userName = s.optString("userName", "User"),
                    isMine = uid == myUserId,
                    type = s.optString("type", "text"),
                    text = s.optString("text"),
                    bgColorHex = 0xFF00A884,
                    privacy = s.optString("privacy", "contacts"),
                    createdAt = s.optLong("createdAt", System.currentTimeMillis()),
                    expiresAt = s.optLong("expiresAt", System.currentTimeMillis() + 86_400_000L)
                )
            )
        }
    }

    private fun ensureWebSocketConnected(baseUrl: String, token: String, myUserId: String) {
        if (webSocket != null) return
        val wsUrl = baseUrl.trimEnd('/')
            .replace("https://", "wss://")
            .replace("http://", "ws://") + "/ws?token=$token"
        val req = Request.Builder().url(wsUrl).build()
        webSocket = api.client.newWebSocket(req, object : WebSocketListener() {
            override fun onMessage(ws: WebSocket, text: String) {
                scope.launch {
                    runCatching {
                        val obj = JSONObject(text)
                        if (obj.optString("event") == "message:new") {
                            val m = obj.optJSONObject("data") ?: return@launch
                            val wrapper = JSONObject().put("messages", JSONArray().put(m))
                            applyServerDeltas(wrapper, myUserId)
                        }
                    }
                }
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                webSocket = null
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                webSocket = null
            }
        })
    }

    private fun disconnectWebSocket() {
        webSocket?.close(1000, "Offline")
        webSocket = null
    }
}
