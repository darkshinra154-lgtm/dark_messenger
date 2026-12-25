package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.CallEntity
import com.example.data.local.ChannelEntity
import com.example.data.local.ChannelPostEntity
import com.example.data.local.ChatEntity
import com.example.data.local.CustomListEntity
import com.example.data.local.MessageEntity
import com.example.data.local.OutboxActionEntity
import com.example.data.local.StatusEntity
import com.example.data.prefs.PreferencesManager
import com.example.data.prefs.UserProfile
import com.example.data.remote.DigitalChatApi
import com.example.data.sync.SyncManager
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ChatRepository(
    val db: AppDatabase,
    val prefs: PreferencesManager,
    val api: DigitalChatApi,
    val syncManager: SyncManager
) {
    val chats: Flow<List<ChatEntity>> = db.chatDao().observeAll()
    val statuses: Flow<List<StatusEntity>> = db.statusDao().observeActive()
    val channels: Flow<List<ChannelEntity>> = db.channelDao().observeAll()
    val calls: Flow<List<CallEntity>> = db.callDao().observeAll()
    val customLists: Flow<List<CustomListEntity>> = db.customListDao().observeAll()
    val starredMessages: Flow<List<MessageEntity>> = db.messageDao().observeStarred()
    val scheduledMessages: Flow<List<MessageEntity>> = db.messageDao().observeScheduled()
    val outboxActions: Flow<List<OutboxActionEntity>> = db.outboxDao().observeAll()

    fun observeMessages(chatId: String): Flow<List<MessageEntity>> = db.messageDao().observeByChat(chatId)
    fun observeChannelPosts(channelId: String): Flow<List<ChannelPostEntity>> = db.channelDao().observePosts(channelId)

    suspend fun ensureSeeded() {
        val snap = prefs.getSnapshot()
        if (!snap.isSeeded) {
            db.chatDao().upsertAll(SeedData.chats())
            db.messageDao().upsertAll(SeedData.messages())
            db.statusDao().upsertAll(SeedData.statuses())
            db.channelDao().upsertAll(SeedData.channels())
            db.channelDao().upsertPosts(SeedData.channelPosts())
            db.callDao().upsertAll(SeedData.calls())
            SeedData.customLists().forEach { db.customListDao().upsert(it) }
            prefs.setSeeded()
        }
    }

    suspend fun sendMessage(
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
        val snap = prefs.getSnapshot()
        val now = System.currentTimeMillis()
        val clientId = "cli_${UUID.randomUUID()}"
        val msg = MessageEntity(
            id = clientId,
            clientId = clientId,
            chatId = chatId,
            senderId = snap.user.id,
            senderName = snap.user.displayName,
            isFromMe = true,
            type = type,
            body = body,
            extraData = extraData,
            replyToId = replyToId,
            replyPreview = replyPreview,
            isViewOnce = isViewOnce,
            isForwarded = isForwarded,
            scheduledAt = scheduledAt,
            status = "PENDING",
            createdAt = now
        )
        db.messageDao().upsert(msg)

        if (scheduledAt == 0L) {
            val chat = db.chatDao().getById(chatId)
            if (chat != null) {
                val preview = when (type) {
                    "voice" -> "🎤 رسالة صوتية"
                    "video_note" -> "🎥 فيديو دائري"
                    "poll" -> "📊 $body"
                    "event" -> "📅 $body"
                    "location" -> "📍 موقع مشارَك"
                    "contact" -> "👤 بطاقة جهة اتصال"
                    "document" -> "📄 $body"
                    "image" -> "🖼️ $body"
                    else -> body
                }
                db.chatDao().upsert(
                    chat.copy(
                        lastMessageText = preview,
                        lastMessageSender = snap.user.displayName,
                        lastMessageTime = now,
                        lastMessageStatus = "PENDING",
                        lastMessageFromMe = true,
                        draftText = ""
                    )
                )
            }
        }

        // Queue in Outbox for WhatsApp-style offline-first sync
        val payload = JSONObject().apply {
            put("clientId", clientId)
            put("chatId", chatId)
            put("type", type)
            put("body", body)
            put("replyToId", replyToId)
            put("replyPreview", replyPreview)
            put("viewOnce", isViewOnce)
            put("scheduledAt", if (scheduledAt > 0L) scheduledAt else JSONObject.NULL)
            put("createdAt", now)
        }
        db.outboxDao().insert(
            OutboxActionEntity(
                id = "out_${UUID.randomUUID()}",
                actionType = "SEND_MESSAGE",
                clientId = clientId,
                chatId = chatId,
                payloadJson = payload.toString()
            )
        )
        syncManager.triggerSyncNow()
    }

    suspend fun editMessage(messageId: String, newBody: String) {
        val msg = db.messageDao().getById(messageId) ?: return
        db.messageDao().upsert(msg.copy(body = newBody, isEdited = true))
        val payload = JSONObject().apply {
            put("messageId", msg.id)
            put("clientId", msg.clientId)
            put("body", newBody)
        }
        db.outboxDao().insert(
            OutboxActionEntity(
                id = "out_${UUID.randomUUID()}",
                actionType = "EDIT_MESSAGE",
                clientId = msg.clientId,
                chatId = msg.chatId,
                payloadJson = payload.toString()
            )
        )
        syncManager.triggerSyncNow()
    }

    suspend fun deleteMessage(messageId: String, forAll: Boolean) {
        val msg = db.messageDao().getById(messageId) ?: return
        if (forAll) {
            db.messageDao().upsert(msg.copy(isDeletedForAll = true, body = "", reactions = ""))
            val payload = JSONObject().apply {
                put("messageId", msg.id)
                put("clientId", msg.clientId)
                put("forAll", true)
            }
            db.outboxDao().insert(
                OutboxActionEntity(
                    id = "out_${UUID.randomUUID()}",
                    actionType = "DELETE_MESSAGE",
                    clientId = msg.clientId,
                    chatId = msg.chatId,
                    payloadJson = payload.toString()
                )
            )
            syncManager.triggerSyncNow()
        } else {
            db.messageDao().deleteById(messageId)
        }
    }

    suspend fun toggleReaction(messageId: String, emoji: String) {
        val msg = db.messageDao().getById(messageId) ?: return
        val mySet = msg.myReactions.split(",").filter { it.isNotBlank() }.toMutableSet()
        val map = linkedMapOf<String, Int>()
        msg.reactions.split("|").filter { it.contains(":") }.forEach {
            val parts = it.split(":")
            map[parts[0]] = parts.getOrNull(1)?.toIntOrNull() ?: 1
        }
        if (mySet.contains(emoji)) {
            mySet.remove(emoji)
            val count = (map[emoji] ?: 1) - 1
            if (count <= 0) map.remove(emoji) else map[emoji] = count
        } else {
            mySet.add(emoji)
            map[emoji] = (map[emoji] ?: 0) + 1
        }
        val formatted = map.entries.joinToString("|") { "${it.key}:${it.value}" }
        db.messageDao().upsert(msg.copy(reactions = formatted, myReactions = mySet.joinToString(",")))
        val payload = JSONObject().apply {
            put("messageId", msg.id)
            put("clientId", msg.clientId)
            put("emoji", emoji)
        }
        db.outboxDao().insert(
            OutboxActionEntity(
                id = "out_${UUID.randomUUID()}",
                actionType = "REACT_MESSAGE",
                clientId = msg.clientId,
                chatId = msg.chatId,
                payloadJson = payload.toString()
            )
        )
        syncManager.triggerSyncNow()
    }

    suspend fun toggleStar(messageId: String) {
        val msg = db.messageDao().getById(messageId) ?: return
        db.messageDao().upsert(msg.copy(isStarred = !msg.isStarred))
    }

    suspend fun togglePinMessage(messageId: String) {
        val msg = db.messageDao().getById(messageId) ?: return
        db.messageDao().upsert(msg.copy(isPinned = !msg.isPinned))
    }

    suspend fun toggleKeepMessage(messageId: String) {
        val msg = db.messageDao().getById(messageId) ?: return
        db.messageDao().upsert(msg.copy(isKept = !msg.isKept))
    }

    suspend fun markViewOnceOpened(messageId: String) {
        val msg = db.messageDao().getById(messageId) ?: return
        db.messageDao().upsert(msg.copy(isViewOnceOpened = true))
    }

    suspend fun votePoll(messageId: String, optionId: String) {
        val msg = db.messageDao().getById(messageId) ?: return
        val obj = runCatching { JSONObject(msg.extraData) }.getOrElse { return }
        val multiple = obj.optBoolean("multiple", false)
        val myVotesArr = obj.optJSONArray("myVotes") ?: JSONArray()
        val myVotes = mutableSetOf<String>()
        for (i in 0 until myVotesArr.length()) myVotes.add(myVotesArr.getString(i))

        val options = obj.optJSONArray("options") ?: return
        if (!multiple) {
            for (i in 0 until options.length()) {
                val o = options.getJSONObject(i)
                val oid = o.optString("id")
                if (myVotes.contains(oid) && oid != optionId) {
                    o.put("votes", (o.optInt("votes", 0) - 1).coerceAtLeast(0))
                }
            }
            myVotes.clear()
        }
        for (i in 0 until options.length()) {
            val o = options.getJSONObject(i)
            if (o.optString("id") == optionId) {
                if (myVotes.contains(optionId)) {
                    myVotes.remove(optionId)
                    o.put("votes", (o.optInt("votes", 0) - 1).coerceAtLeast(0))
                } else {
                    myVotes.add(optionId)
                    o.put("votes", o.optInt("votes", 0) + 1)
                }
            }
        }
        val newMyVotes = JSONArray()
        myVotes.forEach { newMyVotes.put(it) }
        obj.put("myVotes", newMyVotes)
        db.messageDao().upsert(msg.copy(extraData = obj.toString()))
    }

    suspend fun rsvpEvent(messageId: String, choice: String) {
        val msg = db.messageDao().getById(messageId) ?: return
        val obj = runCatching { JSONObject(msg.extraData) }.getOrElse { return }
        val prev = obj.optString("myRsvp", "")
        if (prev == choice) return
        if (prev.isNotBlank()) {
            obj.put(prev, (obj.optInt(prev, 0) - 1).coerceAtLeast(0))
        }
        obj.put(choice, obj.optInt(choice, 0) + 1)
        obj.put("myRsvp", choice)
        db.messageDao().upsert(msg.copy(extraData = obj.toString()))
    }

    suspend fun updateChat(chatId: String, transform: (ChatEntity) -> ChatEntity) {
        val chat = db.chatDao().getById(chatId) ?: return
        db.chatDao().upsert(transform(chat))
    }

    suspend fun createChat(title: String, isGroup: Boolean, description: String = "", memberCount: Int = 2): ChatEntity {
        val initials = title.trim().split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase().ifBlank { "DC" }
        val chat = ChatEntity(
            id = "chat_${UUID.randomUUID()}",
            title = title.trim(),
            subtitle = if (isGroup) "$memberCount members" else "@${title.lowercase().replace(" ", "_")}",
            type = if (isGroup) "group" else "direct",
            avatarInitials = initials,
            avatarColorIndex = (0..7).random(),
            lastMessageText = if (isGroup) "تم إنشاء المجموعة" else "ابدأ المحادثة الآن!",
            lastMessageTime = System.currentTimeMillis(),
            memberCount = if (isGroup) memberCount else 2,
            description = description,
            inviteCode = if (isGroup) "DC-${UUID.randomUUID().toString().take(6).uppercase()}" else "",
            onlineCount = if (isGroup) 1 else 0
        )
        db.chatDao().upsert(chat)
        return chat
    }

    suspend fun postStatus(text: String, bgColorHex: Long, isGroup: Boolean = false, groupName: String = "") {
        val snap = prefs.getSnapshot()
        val id = "st_${UUID.randomUUID()}"
        val status = StatusEntity(
            id = id,
            userId = snap.user.id,
            userName = snap.user.displayName,
            isMine = true,
            isGroupStatus = isGroup,
            groupName = groupName,
            type = "text",
            text = text,
            bgColorHex = bgColorHex,
            likesCount = 0,
            viewsCount = 0
        )
        db.statusDao().upsert(status)
        val payload = JSONObject().apply {
            put("clientId", id)
            put("type", "text")
            put("text", text)
            put("bgColorHex", "#${bgColorHex.toString(16).takeLast(6)}")
        }
        db.outboxDao().insert(
            OutboxActionEntity(
                id = "out_${UUID.randomUUID()}",
                actionType = "POST_STATUS",
                clientId = id,
                payloadJson = payload.toString()
            )
        )
        syncManager.triggerSyncNow()
    }

    suspend fun toggleStatusLike(status: StatusEntity) {
        val liked = !status.isLikedByMe
        db.statusDao().upsert(
            status.copy(
                isLikedByMe = liked,
                likesCount = (status.likesCount + if (liked) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun markStatusViewed(status: StatusEntity) {
        if (!status.isViewed) {
            db.statusDao().upsert(status.copy(isViewed = true, viewsCount = status.viewsCount + 1))
        }
    }

    suspend fun toggleFollowChannel(channel: ChannelEntity) {
        val next = !channel.isFollowed
        db.channelDao().upsert(
            channel.copy(
                isFollowed = next,
                followersCount = (channel.followersCount + if (next) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun toggleMuteChannel(channel: ChannelEntity) {
        db.channelDao().upsert(channel.copy(isMuted = !channel.isMuted))
    }

    suspend fun createChannel(name: String, description: String) {
        val handle = name.lowercase().replace(Regex("[^a-z0-9_]"), "").ifBlank { "channel" }
        val ch = ChannelEntity(
            id = "ch_${UUID.randomUUID()}",
            name = name.trim(),
            handle = handle,
            description = description.trim(),
            followersCount = 1,
            isFollowed = true,
            isMuted = false,
            isOwnedByMe = true,
            avatarColorIndex = (0..7).random(),
            latestPostText = "تم إنشاء القناة الجديدة 🎉"
        )
        db.channelDao().upsert(ch)
        db.channelDao().upsertPost(
            ChannelPostEntity(
                id = "cp_${UUID.randomUUID()}",
                channelId = ch.id,
                body = "مرحباً بالمتابعين في قناة ${ch.name}!"
            )
        )
    }

    suspend fun addChannelPost(channel: ChannelEntity, text: String) {
        val post = ChannelPostEntity(
            id = "cp_${UUID.randomUUID()}",
            channelId = channel.id,
            body = text.trim(),
            viewsCount = 1,
            reactions = "👍:1"
        )
        db.channelDao().upsertPost(post)
        db.channelDao().upsert(
            channel.copy(latestPostText = text.trim(), latestPostTime = System.currentTimeMillis())
        )
    }

    suspend fun recordCall(contactName: String, isVideo: Boolean, durationSec: Int, direction: String = "outgoing", isGroup: Boolean = false) {
        val initials = contactName.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase().ifBlank { "DC" }
        db.callDao().upsert(
            CallEntity(
                id = "call_${UUID.randomUUID()}",
                contactName = contactName,
                contactInitials = initials,
                avatarColorIndex = (0..7).random(),
                isVideo = isVideo,
                direction = direction,
                isGroup = isGroup,
                participantsCount = if (isGroup) 4 else 2,
                durationSec = durationSec,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun createCustomList(name: String, emoji: String = "📌") {
        db.customListDao().upsert(
            CustomListEntity(
                id = "list_${UUID.randomUUID()}",
                name = name.trim(),
                emoji = emoji,
                sortOrder = 99
            )
        )
    }

    suspend fun exportLocalBackupJson(): String {
        val chatsList = db.chatDao().getAllOnce()
        val msgsList = db.messageDao().getRecentOnce()
        val snap = prefs.getSnapshot()
        return JSONObject().apply {
            put("app", "Digital Chat")
            put("exportedAt", System.currentTimeMillis())
            put("user", JSONObject().apply {
                put("displayName", snap.user.displayName)
                put("username", snap.user.username)
                put("email", snap.user.email)
                put("phoneOptional", snap.user.phone)
            })
            put("chatsCount", chatsList.size)
            put("messagesCount", msgsList.size)
            put("syncSeq", snap.lastSyncSeq)
        }.toString(2)
    }

    suspend fun signInOffline(displayName: String, email: String, username: String, phone: String, provider: String = "offline") {
        val user = UserProfile(
            id = "usr_${UUID.randomUUID().toString().take(8)}",
            displayName = displayName.ifBlank { "مستخدم ديجيتال شات" },
            username = username.removePrefix("@").ifBlank { "digital_user" },
            email = email.ifBlank { "user@digitalchat.local" },
            phone = phone.trim(),
            about = "متاح على ديجيتال شات ✨",
            provider = provider
        )
        prefs.saveSession(token = "", user = user)
        ensureSeeded()
    }
}
