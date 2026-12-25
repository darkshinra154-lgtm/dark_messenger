package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String = "",
    val type: String = "direct", // direct, group, community, self
    val avatarInitials: String = "DC",
    val avatarColorIndex: Int = 0,
    val lastMessageText: String = "",
    val lastMessageSender: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val lastMessageStatus: String = "READ", // PENDING, SENT, DELIVERED, READ
    val lastMessageFromMe: Boolean = false,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isArchived: Boolean = false,
    val isLocked: Boolean = false,
    val isFavorite: Boolean = false,
    val hasMention: Boolean = false,
    val draftText: String = "",
    val isOnline: Boolean = false,
    val onlineCount: Int = 0,
    val disappearingHours: Int = 0, // 0 off, 24, 168 (7d), 2160 (90d)
    val isUnknownSender: Boolean = false,
    val isRestricted: Boolean = false,
    val memberCount: Int = 2,
    val description: String = "",
    val inviteCode: String = "",
    val permSendAll: Boolean = true,
    val permEditAll: Boolean = false,
    val permAddAll: Boolean = true,
    val permApproveNew: Boolean = false,
    val permPinAll: Boolean = true,
    val permSendHistory: Boolean = false,
    val customListIds: String = "", // comma separated
    val memberTagsJson: String = "", // simple "Name:Tag|Name2:Tag2"
    val joinRequestsJson: String = "", // simple "id:name:reason|..."
    val serverSeq: Long = 0L
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val clientId: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val isFromMe: Boolean,
    val type: String = "text", // text, voice, video_note, image, document, location, contact, poll, event, system
    val body: String,
    val extraData: String = "", // JSON metadata for poll/event/voice/image/location/contact
    val translatedBody: String = "",
    val replyToId: String = "",
    val replyPreview: String = "",
    val reactions: String = "", // "❤️:2|👍:1"
    val myReactions: String = "", // "❤️,👍"
    val isStarred: Boolean = false,
    val isPinned: Boolean = false,
    val isKept: Boolean = false,
    val isForwarded: Boolean = false,
    val isViewOnce: Boolean = false,
    val isViewOnceOpened: Boolean = false,
    val isEdited: Boolean = false,
    val isDeletedForAll: Boolean = false,
    val scheduledAt: Long = 0L,
    val status: String = "PENDING", // PENDING, SENT, DELIVERED, READ
    val createdAt: Long = System.currentTimeMillis(),
    val serverSeq: Long = 0L
)

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val isMine: Boolean = false,
    val isGroupStatus: Boolean = false,
    val groupName: String = "",
    val type: String = "text", // text, image, voice
    val text: String,
    val drawableName: String = "",
    val bgColorHex: Long = 0xFF00A884,
    val isViewed: Boolean = false,
    val isLikedByMe: Boolean = false,
    val likesCount: Int = 0,
    val viewsCount: Int = 0,
    val privacy: String = "contacts",
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 24L * 60 * 60 * 1000
)

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val handle: String,
    val description: String,
    val followersCount: Int,
    val isFollowed: Boolean = false,
    val isMuted: Boolean = true,
    val isVerified: Boolean = false,
    val isOwnedByMe: Boolean = false,
    val bannerDrawable: String = "",
    val avatarColorIndex: Int = 0,
    val latestPostText: String = "",
    val latestPostTime: Long = System.currentTimeMillis(),
    val latestPostViews: Int = 0,
    val latestPostReactions: String = "🔥:42|👍:18"
)

@Entity(tableName = "channel_posts")
data class ChannelPostEntity(
    @PrimaryKey val id: String,
    val channelId: String,
    val type: String = "text", // text, image, poll
    val body: String,
    val drawableName: String = "",
    val viewsCount: Int = 0,
    val reactions: String = "👍:12|❤️:8",
    val myReaction: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey val id: String,
    val contactName: String,
    val contactInitials: String,
    val avatarColorIndex: Int = 0,
    val isVideo: Boolean = false,
    val direction: String = "incoming", // incoming, outgoing, missed
    val isGroup: Boolean = false,
    val participantsCount: Int = 2,
    val durationSec: Int = 0,
    val isFavorite: Boolean = false,
    val linkCode: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_lists")
data class CustomListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val emoji: String = "💬",
    val sortOrder: Int = 0
)

@Entity(tableName = "outbox_actions")
data class OutboxActionEntity(
    @PrimaryKey val id: String,
    val actionType: String, // SEND_MESSAGE, EDIT_MESSAGE, DELETE_MESSAGE, REACT_MESSAGE, POST_STATUS
    val clientId: String,
    val chatId: String = "",
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis(),
    val attempts: Int = 0,
    val status: String = "PENDING" // PENDING, SYNCING, FAILED
)
