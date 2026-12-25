package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chats ORDER BY isPinned DESC, lastMessageTime DESC")
    fun observeAll(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<ChatEntity?>

    @Query("SELECT * FROM chats WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ChatEntity?

    @Query("SELECT * FROM chats")
    suspend fun getAllOnce(): List<ChatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(chat: ChatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(chats: List<ChatEntity>)

    @Update
    suspend fun update(chat: ChatEntity)

    @Query("DELETE FROM chats WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId = :chatId AND scheduledAt = 0 ORDER BY createdAt ASC")
    fun observeByChat(chatId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE isStarred = 1 ORDER BY createdAt DESC")
    fun observeStarred(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE scheduledAt > 0 ORDER BY scheduledAt ASC")
    fun observeScheduled(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE isPinned = 1 AND chatId = :chatId ORDER BY createdAt DESC")
    fun observePinnedByChat(chatId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE clientId = :clientId LIMIT 1")
    suspend fun getByClientId(clientId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE body LIKE '%' || :query || '%' ORDER BY createdAt DESC LIMIT 50")
    suspend fun searchText(query: String): List<MessageEntity>

    @Query("SELECT * FROM messages ORDER BY createdAt DESC LIMIT 200")
    suspend fun getRecentOnce(): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(messages: List<MessageEntity>)

    @Query("UPDATE messages SET status = :status, serverSeq = :seq WHERE clientId = :clientId")
    suspend fun markSynced(clientId: String, status: String, seq: Long)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM messages WHERE chatId = :chatId AND isStarred = 0")
    suspend fun clearChatKeepStarred(chatId: String)

    @Query("DELETE FROM messages WHERE chatId = :chatId")
    suspend fun clearChatAll(chatId: String)
}

@Dao
interface StatusDao {
    @Query("SELECT * FROM statuses WHERE expiresAt > :now ORDER BY isMine DESC, createdAt DESC")
    fun observeActive(now: Long = System.currentTimeMillis()): Flow<List<StatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(status: StatusEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(statuses: List<StatusEntity>)

    @Query("DELETE FROM statuses WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels ORDER BY isFollowed DESC, followersCount DESC")
    fun observeAll(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channel_posts WHERE channelId = :channelId ORDER BY createdAt DESC")
    fun observePosts(channelId: String): Flow<List<ChannelPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(channel: ChannelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(channels: List<ChannelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPost(post: ChannelPostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPosts(posts: List<ChannelPostEntity>)
}

@Dao
interface CallDao {
    @Query("SELECT * FROM calls ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<CallEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(call: CallEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(calls: List<CallEntity>)

    @Query("DELETE FROM calls WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CustomListDao {
    @Query("SELECT * FROM custom_lists ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<CustomListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(list: CustomListEntity)

    @Query("DELETE FROM custom_lists WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface OutboxDao {
    @Query("SELECT * FROM outbox_actions ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<OutboxActionEntity>>

    @Query("SELECT * FROM outbox_actions WHERE status != 'SYNCED' ORDER BY createdAt ASC")
    suspend fun getPendingOnce(): List<OutboxActionEntity>

    @Query("SELECT COUNT(*) FROM outbox_actions")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(action: OutboxActionEntity)

    @Query("DELETE FROM outbox_actions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE outbox_actions SET attempts = attempts + 1, status = :status WHERE id = :id")
    suspend fun markAttempt(id: String, status: String)
}
