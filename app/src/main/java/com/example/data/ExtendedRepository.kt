package com.example.data

import com.example.data.local.AiMessageEntity
import com.example.data.local.AppDatabase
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
import com.example.data.prefs.ExtendedPreferences
import com.example.data.prefs.PreferencesManager
import com.example.data.remote.AiApiClient
import kotlinx.coroutines.flow.first
import java.util.UUID

class ExtendedRepository(
    private val db: AppDatabase,
    val extPrefs: ExtendedPreferences,
    private val prefs: PreferencesManager,
    val aiClient: AiApiClient
) {
    private val dao = db.extendedDao()

    val communities = dao.observeCommunities()
    val broadcasts = dao.observeBroadcasts()
    val catalog = dao.observeCatalog()
    val quickReplies = dao.observeQuickReplies()
    val labels = dao.observeLabels()
    val devices = dao.observeDevices()
    val stickers = dao.observeStickers()
    val aiMessages = dao.observeAiMessages()
    val securityAlerts = dao.observeSecurityAlerts()
    val blockedUsers = dao.observeBlockedUsers()
    val templates = dao.observeTemplates()

    fun observeThreads(chatId: String) = dao.observeThreads(chatId)

    suspend fun ensureSeeded() {
        val snap = extPrefs.flow.first()
        if (!snap.extSeeded) {
            dao.upsertCommunities(ExtendedSeedData.communities())
            dao.upsertBroadcasts(ExtendedSeedData.broadcasts())
            dao.upsertCatalogItems(ExtendedSeedData.catalog())
            dao.upsertQuickReplies(ExtendedSeedData.quickReplies())
            dao.upsertLabels(ExtendedSeedData.labels())
            dao.upsertDevices(ExtendedSeedData.devices())
            dao.upsertStickers(ExtendedSeedData.stickers())
            dao.upsertSecurityAlerts(ExtendedSeedData.securityAlerts())
            dao.upsertThreads(ExtendedSeedData.threads())
            dao.upsertTemplates(ExtendedSeedData.templates())
            extPrefs.update { it.copy(extSeeded = true) }
        }
    }

    suspend fun createCommunity(name: String, description: String, guidelines: String) {
        dao.upsertCommunity(
            CommunityEntity(
                id = "comm_${UUID.randomUUID()}",
                name = name.trim(),
                description = description.trim(),
                guidelines = guidelines.trim().ifBlank { "احترام متبادل ومشاركة مفيدة." },
                subGroupNames = "إعلانات المجتمع|النقاش العام",
                inviteCode = "COM-${UUID.randomUUID().toString().take(6).uppercase()}",
                latestAnnouncement = "تم إنشاء المجتمع بنجاح!"
            )
        )
    }

    suspend fun createBroadcast(name: String, recipients: List<String>) {
        dao.upsertBroadcast(
            BroadcastListEntity(
                id = "bcast_${UUID.randomUUID()}",
                name = name.trim(),
                recipientsSummary = recipients.joinToString("|"),
                recipientsCount = recipients.size,
                lastSentAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateBroadcastSent(item: BroadcastListEntity, message: String) {
        dao.upsertBroadcast(item.copy(lastMessage = message, lastSentAt = System.currentTimeMillis()))
    }

    suspend fun addCatalogItem(name: String, price: Double, description: String) {
        dao.upsertCatalogItem(
            CatalogItemEntity(id = "cat_${UUID.randomUUID()}", name = name.trim(), price = price, description = description.trim())
        )
    }

    suspend fun updateCartQty(item: CatalogItemEntity, delta: Int) {
        dao.upsertCatalogItem(item.copy(inCartQty = (item.inCartQty + delta).coerceAtLeast(0)))
    }

    suspend fun addQuickReply(shortcut: String, text: String) {
        dao.upsertQuickReply(
            QuickReplyEntity(id = "qr_${UUID.randomUUID()}", shortcut = shortcut.trim().removePrefix("/"), text = text.trim())
        )
    }

    suspend fun addLabel(name: String, colorHex: Long) {
        dao.upsertLabel(BusinessLabelEntity(id = "lbl_${UUID.randomUUID()}", name = name.trim(), colorHex = colorHex))
    }

    suspend fun linkDevice(name: String, platform: String) {
        dao.upsertDevice(LinkedDeviceEntity(id = "dev_${UUID.randomUUID()}", name = name.trim(), platform = platform))
        dao.upsertSecurityAlert(
            SecurityAlertEntity(
                id = "sec_${UUID.randomUUID()}",
                title = "تم ربط جهاز جديد",
                detail = "$name ($platform)",
                severity = "warning"
            )
        )
    }

    suspend fun removeDevice(id: String) = dao.deleteDevice(id)
    suspend fun logoutAllDevices() = dao.clearNonPrimaryDevices()

    suspend fun addSticker(label: String, emoji: String, packName: String, hasEffect: Boolean = false) {
        dao.upsertSticker(
            StickerEntity(id = "stk_${UUID.randomUUID()}", label = label.trim(), emoji = emoji.trim(), packName = packName.trim(), hasEffect = hasEffect)
        )
    }

    suspend fun toggleStickerFavorite(s: StickerEntity) = dao.upsertSticker(s.copy(isFavorite = !s.isFavorite))

    suspend fun blockUser(name: String, handle: String) {
        dao.upsertBlocked(BlockedUserEntity(id = "blk_${UUID.randomUUID()}", name = name.trim(), handle = handle.trim()))
    }

    suspend fun unblockUser(id: String) = dao.unblock(id)

    suspend fun createThread(chatId: String, title: String, initialMsg: String) {
        dao.upsertThread(
            GroupThreadEntity(
                id = "thr_${UUID.randomUUID()}",
                chatId = chatId,
                title = title.trim(),
                replyCount = 1,
                lastMessage = initialMsg.trim()
            )
        )
    }

    suspend fun addTemplate(title: String, body: String) {
        dao.upsertTemplate(MessageTemplateEntity(id = "tpl_${UUID.randomUUID()}", title = title.trim(), body = body.trim()))
    }

    suspend fun deleteTemplate(id: String) = dao.deleteTemplate(id)

    suspend fun askGeminiChat(prompt: String) {
        dao.upsertAiMessage(AiMessageEntity(id = "ai_${UUID.randomUUID()}", isFromUser = true, text = prompt))
        val snap = prefs.getSnapshot()
        val res = aiClient.askGemini(snap.serverUrl, snap.authToken, prompt)
        val replyText = if (res.ok && res.text.isNotBlank()) res.text else res.error
        dao.upsertAiMessage(AiMessageEntity(id = "ai_${UUID.randomUUID()}", isFromUser = false, text = replyText))
    }

    suspend fun clearAiHistory() = dao.clearAiHistory()
}
