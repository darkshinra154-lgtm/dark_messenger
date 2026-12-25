package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatEntity::class,
        MessageEntity::class,
        StatusEntity::class,
        ChannelEntity::class,
        ChannelPostEntity::class,
        CallEntity::class,
        CustomListEntity::class,
        OutboxActionEntity::class,
        CommunityEntity::class,
        BroadcastListEntity::class,
        CatalogItemEntity::class,
        QuickReplyEntity::class,
        BusinessLabelEntity::class,
        LinkedDeviceEntity::class,
        StickerEntity::class,
        AiMessageEntity::class,
        SecurityAlertEntity::class,
        BlockedUserEntity::class,
        GroupThreadEntity::class,
        MessageTemplateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun statusDao(): StatusDao
    abstract fun channelDao(): ChannelDao
    abstract fun callDao(): CallDao
    abstract fun customListDao(): CustomListDao
    abstract fun outboxDao(): OutboxDao
    abstract fun extendedDao(): ExtendedDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "digital_chat.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
