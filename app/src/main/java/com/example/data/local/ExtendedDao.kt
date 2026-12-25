package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExtendedDao {
    // Communities (Unit 8)
    @Query("SELECT * FROM communities ORDER BY createdAt DESC")
    fun observeCommunities(): Flow<List<CommunityEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCommunity(item: CommunityEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCommunities(items: List<CommunityEntity>)
    @Query("DELETE FROM communities WHERE id = :id")
    suspend fun deleteCommunity(id: String)

    // Broadcast Lists (Unit 13)
    @Query("SELECT * FROM broadcast_lists ORDER BY lastSentAt DESC")
    fun observeBroadcasts(): Flow<List<BroadcastListEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBroadcast(item: BroadcastListEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBroadcasts(items: List<BroadcastListEntity>)
    @Query("DELETE FROM broadcast_lists WHERE id = :id")
    suspend fun deleteBroadcast(id: String)

    // Business (Unit 20)
    @Query("SELECT * FROM catalog_items ORDER BY createdAt DESC")
    fun observeCatalog(): Flow<List<CatalogItemEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalogItem(item: CatalogItemEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalogItems(items: List<CatalogItemEntity>)
    @Query("DELETE FROM catalog_items WHERE id = :id")
    suspend fun deleteCatalogItem(id: String)

    @Query("SELECT * FROM quick_replies ORDER BY shortcut ASC")
    fun observeQuickReplies(): Flow<List<QuickReplyEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuickReply(item: QuickReplyEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuickReplies(items: List<QuickReplyEntity>)
    @Query("DELETE FROM quick_replies WHERE id = :id")
    suspend fun deleteQuickReply(id: String)

    @Query("SELECT * FROM business_labels ORDER BY name ASC")
    fun observeLabels(): Flow<List<BusinessLabelEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLabel(item: BusinessLabelEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLabels(items: List<BusinessLabelEntity>)
    @Query("DELETE FROM business_labels WHERE id = :id")
    suspend fun deleteLabel(id: String)

    // Linked Devices (Unit 16)
    @Query("SELECT * FROM linked_devices ORDER BY isPrimary DESC, lastActiveAt DESC")
    fun observeDevices(): Flow<List<LinkedDeviceEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDevice(item: LinkedDeviceEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDevices(items: List<LinkedDeviceEntity>)
    @Query("DELETE FROM linked_devices WHERE id = :id")
    suspend fun deleteDevice(id: String)
    @Query("DELETE FROM linked_devices WHERE isPrimary = 0")
    suspend fun clearNonPrimaryDevices()

    // Stickers (Unit 6)
    @Query("SELECT * FROM stickers ORDER BY isFavorite DESC, packName ASC")
    fun observeStickers(): Flow<List<StickerEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSticker(item: StickerEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStickers(items: List<StickerEntity>)

    // AI Chat (Unit 19)
    @Query("SELECT * FROM ai_messages ORDER BY createdAt ASC")
    fun observeAiMessages(): Flow<List<AiMessageEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiMessage(item: AiMessageEntity)
    @Query("DELETE FROM ai_messages")
    suspend fun clearAiHistory()

    // Security Alerts (Unit 1)
    @Query("SELECT * FROM security_alerts ORDER BY timestamp DESC")
    fun observeSecurityAlerts(): Flow<List<SecurityAlertEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSecurityAlert(item: SecurityAlertEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSecurityAlerts(items: List<SecurityAlertEntity>)

    // Blocked Users (Unit 17)
    @Query("SELECT * FROM blocked_users ORDER BY blockedAt DESC")
    fun observeBlockedUsers(): Flow<List<BlockedUserEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlocked(item: BlockedUserEntity)
    @Query("DELETE FROM blocked_users WHERE id = :id")
    suspend fun unblock(id: String)

    // Group Threads (Unit 26)
    @Query("SELECT * FROM group_threads WHERE chatId = :chatId ORDER BY updatedAt DESC")
    fun observeThreads(chatId: String): Flow<List<GroupThreadEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThread(item: GroupThreadEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThreads(items: List<GroupThreadEntity>)

    // Personal Templates (Unit 26)
    @Query("SELECT * FROM message_templates ORDER BY title ASC")
    fun observeTemplates(): Flow<List<MessageTemplateEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplate(item: MessageTemplateEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplates(items: List<MessageTemplateEntity>)
    @Query("DELETE FROM message_templates WHERE id = :id")
    suspend fun deleteTemplate(id: String)
}
