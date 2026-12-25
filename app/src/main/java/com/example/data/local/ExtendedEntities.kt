package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "communities")
data class CommunityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val guidelines: String,
    val memberCount: Int = 1,
    val subGroupsCount: Int = 1,
    val subGroupNames: String = "", // pipe-separated
    val inviteCode: String = "",
    val latestAnnouncement: String = "",
    val isAdmin: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "broadcast_lists")
data class BroadcastListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val recipientsSummary: String, // pipe-separated names
    val recipientsCount: Int = 0,
    val lastMessage: String = "",
    val lastSentAt: Long = 0L
)

@Entity(tableName = "catalog_items")
data class CatalogItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val price: Double,
    val currency: String = "USD",
    val description: String = "",
    val inCartQty: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quick_replies")
data class QuickReplyEntity(
    @PrimaryKey val id: String,
    val shortcut: String, // e.g. "price", "hours"
    val text: String
)

@Entity(tableName = "business_labels")
data class BusinessLabelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: Long = 0xFF00A884
)

@Entity(tableName = "linked_devices")
data class LinkedDeviceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val platform: String,
    val lastActiveAt: Long = System.currentTimeMillis(),
    val isPrimary: Boolean = false
)

@Entity(tableName = "stickers")
data class StickerEntity(
    @PrimaryKey val id: String,
    val label: String,
    val emoji: String,
    val packName: String,
    val isFavorite: Boolean = false,
    val hasEffect: Boolean = false // Plus effect sticker
)

@Entity(tableName = "ai_messages")
data class AiMessageEntity(
    @PrimaryKey val id: String,
    val isFromUser: Boolean,
    val text: String,
    val tag: String = "chat", // chat, summary, translate, rewrite
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_alerts")
data class SecurityAlertEntity(
    @PrimaryKey val id: String,
    val title: String,
    val detail: String,
    val severity: String = "info", // info, warning
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "blocked_users")
data class BlockedUserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val handle: String,
    val blockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "group_threads")
data class GroupThreadEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val title: String,
    val replyCount: Int = 0,
    val lastMessage: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "message_templates")
data class MessageTemplateEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String
)
