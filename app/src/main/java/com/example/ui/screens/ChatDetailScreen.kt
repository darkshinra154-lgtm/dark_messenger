package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LooksOne
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChatEntity
import com.example.data.local.GroupThreadEntity
import com.example.data.local.MessageEntity
import com.example.data.local.QuickReplyEntity
import com.example.data.local.StickerEntity
import com.example.i18n.AppStrings
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ChatWallpaperCanvas
import com.example.ui.components.MessageStatusTicks
import com.example.ui.components.formatDuration
import com.example.ui.components.formatTimeShort
import com.example.ui.components.formatWhatsAppText
import com.example.ui.theme.LocalChatColors
import com.example.ui.theme.WarningOrange
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chat: ChatEntity,
    messages: List<MessageEntity>,
    strings: AppStrings,
    onBack: () -> Unit,
    onSendMessage: (body: String, type: String, extra: String, replyToId: String, replyPreview: String, viewOnce: Boolean, scheduledAt: Long) -> Unit,
    onEditMessage: (String, String) -> Unit,
    onDeleteMessage: (String, Boolean) -> Unit,
    onToggleReaction: (String, String) -> Unit,
    onToggleStar: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleKeep: (String) -> Unit,
    onTranslate: (String, String) -> Unit,
    onVotePoll: (String, String) -> Unit,
    onRsvpEvent: (String, String) -> Unit,
    onOpenViewOnce: (String) -> Unit,
    onStartCall: (Boolean) -> Unit,
    onOpenGroupInfo: () -> Unit,
    onUpdateChat: ((ChatEntity) -> ChatEntity) -> Unit,
    onClearChat: (Boolean) -> Unit,
    onForwardRequest: (MessageEntity) -> Unit,
    onCopyText: (String) -> Unit,
    quickReplies: List<QuickReplyEntity> = emptyList(),
    stickers: List<StickerEntity> = emptyList(),
    threads: List<GroupThreadEntity> = emptyList(),
    isRtl: Boolean = true,
    onCreateThread: (title: String, initialMsg: String) -> Unit = { _, _ -> },
    onToggleStickerFavorite: (StickerEntity) -> Unit = {},
    onCreateSticker: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onRequestAiSummarize: ((List<Pair<String, String>>, Boolean, (Boolean, String) -> Unit) -> Unit)? = null,
    onRequestSmartReplies: ((String, (Boolean, List<String>, String) -> Unit) -> Unit)? = null,
    onRequestRewrite: ((String, String, (Boolean, String) -> Unit) -> Unit)? = null,
    onOpenAiAssistant: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val chatColors = LocalChatColors.current
    val listState = rememberLazyListState()
    fun t(ar: String, en: String) = if (isRtl) ar else en

    var composerText by remember(chat.id) { mutableStateOf(chat.draftText) }
    var replyTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var editingTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var selectedMsgForMenu by remember { mutableStateOf<MessageEntity?>(null) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showEmojiRow by remember { mutableStateOf(false) }
    var showStickersSheet by remember { mutableStateOf(false) }
    var showThreadsDialog by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var inChatQuery by remember { mutableStateOf("") }
    var liveLocActive by remember { mutableStateOf(false) }
    var voiceChatActive by remember { mutableStateOf(false) }
    var voiceChatMuted by remember { mutableStateOf(false) }
    var aiSummaryDialog by remember { mutableStateOf<String?>(null) }
    var smartRepliesList by remember { mutableStateOf<List<String>>(emptyList()) }
    var showPollDialog by remember { mutableStateOf(false) }
    var showEventDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var viewOnceArmed by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var viewOnceViewerMsg by remember { mutableStateOf<MessageEntity?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onSendMessage(
                "صورة مرفقة",
                "image",
                JSONObject().put("uri", uri.toString()).toString(),
                replyTarget?.id.orEmpty(),
                replyTarget?.body?.take(40).orEmpty(),
                viewOnceArmed,
                0L
            )
            replyTarget = null
            viewOnceArmed = false
        }
    }

    val pinnedMsgs = remember(messages) { messages.filter { it.isPinned && !it.isDeletedForAll }.take(4) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(chatColors.wallpaperBg)
            .imePadding()
    ) {
        // Top Header Bar
        Surface(
            color = chatColors.topBarBg,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    onUpdateChat { it.copy(draftText = composerText) }
                    onBack()
                }, modifier = Modifier.testTag("chat_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { if (chat.type == "group") onOpenGroupInfo() }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarBadge(
                        initials = chat.avatarInitials,
                        colorIndex = chat.avatarColorIndex,
                        size = 40.dp,
                        isOnline = chat.isOnline
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = chat.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                chat.type == "group" -> "${chat.memberCount} ${strings.members} • ${chat.onlineCount} ${strings.online}"
                                chat.isOnline -> strings.online
                                else -> chat.subtitle.ifBlank { strings.lastSeenToday }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (chat.isOnline) chatColors.primaryAccent else chatColors.subtitle,
                            maxLines = 1
                        )
                    }
                }
                IconButton(onClick = { onStartCall(true) }, modifier = Modifier.testTag("chat_video_call_btn")) {
                    Icon(Icons.Rounded.Videocam, contentDescription = strings.callVideo)
                }
                IconButton(onClick = { onStartCall(false) }, modifier = Modifier.testTag("chat_voice_call_btn")) {
                    Icon(Icons.Rounded.Call, contentDescription = "Voice call")
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        if (chat.type == "group") {
                            DropdownMenuItem(text = { Text(strings.groupInfo) }, onClick = { menuExpanded = false; onOpenGroupInfo() })
                        }
                        DropdownMenuItem(
                            text = { Text(if (chat.isMuted) strings.unmuteChat else strings.muteChat) },
                            onClick = { menuExpanded = false; onUpdateChat { it.copy(isMuted = !it.isMuted) } }
                        )
                        DropdownMenuItem(
                            text = { Text(if (chat.isArchived) strings.unarchiveChat else strings.archiveChat) },
                            onClick = { menuExpanded = false; onUpdateChat { it.copy(isArchived = !it.isArchived) } }
                        )
                        DropdownMenuItem(
                            text = { Text(if (chat.isLocked) strings.unlockChat else strings.lockChat) },
                            onClick = { menuExpanded = false; onUpdateChat { it.copy(isLocked = !it.isLocked) } }
                        )
                        DropdownMenuItem(
                            text = { Text("${strings.disappearingMsgs}: ${if (chat.disappearingHours == 0) "Off" else "${chat.disappearingHours}h"}") },
                            onClick = {
                                menuExpanded = false
                                val next = when (chat.disappearingHours) {
                                    0 -> 24; 24 -> 168; 168 -> 2160; else -> 0
                                }
                                onUpdateChat { it.copy(disappearingHours = next) }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(t("بحث داخل المحادثة", "Search in Chat")) },
                            onClick = { menuExpanded = false; showSearchBar = !showSearchBar }
                        )
                        if (chat.type == "group") {
                            DropdownMenuItem(
                                text = { Text(t("المحادثة الصوتية المباشرة", "Drop-in Voice Chat")) },
                                onClick = { menuExpanded = false; voiceChatActive = !voiceChatActive }
                            )
                            DropdownMenuItem(
                                text = { Text(t("الخيوط الفرعية (Threads)", "Group Threads")) },
                                onClick = { menuExpanded = false; showThreadsDialog = true }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(if (liveLocActive) t("إيقاف الموقع المباشر", "Stop Live Location") else t("مشاركة الموقع المباشر", "Share Live Location")) },
                            onClick = { menuExpanded = false; liveLocActive = !liveLocActive }
                        )
                        if (!chat.isRestricted && onRequestAiSummarize != null) {
                            DropdownMenuItem(
                                text = { Text(t("تلخيص المحادثة (Gemini)", "Summarize with Gemini")) },
                                onClick = {
                                    menuExpanded = false
                                    val pairs = messages.takeLast(25).map { it.senderName to it.body }
                                    onRequestAiSummarize(pairs, chat.isRestricted) { _, txt -> aiSummaryDialog = txt }
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(strings.poll) },
                            onClick = { menuExpanded = false; showPollDialog = true }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.event) },
                            onClick = { menuExpanded = false; showEventDialog = true }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.deleteForMe) },
                            onClick = { menuExpanded = false; showClearConfirm = true }
                        )
                    }
                }
            }
        }

        // In-Chat Search Bar
        AnimatedVisibility(visible = showSearchBar) {
            Surface(color = chatColors.topBarBg, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextField(
                        value = inChatQuery,
                        onValueChange = { inChatQuery = it },
                        placeholder = { Text(t("ابحث في الرسائل...", "Search messages...")) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showSearchBar = false; inChatQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close)
                    }
                }
            }
        }

        // Active Live Location Banner
        AnimatedVisibility(visible = liveLocActive) {
            Surface(color = chatColors.primaryAccent.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PinDrop, contentDescription = null, tint = chatColors.primaryAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(t("الموقع المباشر نشط (1 ساعة)", "Live Location active (1h)"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    TextButton(onClick = { liveLocActive = false }) { Text(t("إيقاف", "Stop"), color = chatColors.danger) }
                }
            }
        }

        // Drop-in Group Voice Chat Bar
        AnimatedVisibility(visible = voiceChatActive && chat.type == "group") {
            Surface(color = chatColors.chipSelectedBg, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = chatColors.primaryAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(t("دردشة صوتية مباشرة • 3 أعضاء", "Drop-in Voice Chat • 3 active"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    TextButton(onClick = { voiceChatMuted = !voiceChatMuted }) {
                        Text(if (voiceChatMuted) t("فتح المايك", "Unmute") else t("كتم", "Mute"))
                    }
                    TextButton(onClick = { voiceChatActive = false }) { Text(t("مغادرة", "Leave"), color = chatColors.danger) }
                }
            }
        }

        // Pinned message banner (up to 4 pinned)
        AnimatedVisibility(visible = pinnedMsgs.isNotEmpty()) {
            val topPin = pinnedMsgs.first()
            Surface(color = chatColors.topBarBg, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.PushPin, null, tint = chatColors.primaryAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = topPin.body,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (pinnedMsgs.size > 1) {
                        Text("${pinnedMsgs.size}", style = MaterialTheme.typography.labelSmall, color = chatColors.primaryAccent)
                    }
                }
            }
        }

        // Scam Alert banner for unknown senders
        AnimatedVisibility(visible = chat.isUnknownSender) {
            Surface(
                color = WarningOrange.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WarningAmber, null, tint = WarningOrange, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.scamAlertTitle, style = MaterialTheme.typography.titleSmall, color = WarningOrange)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(strings.scamAlertDesc, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            onUpdateChat { it.copy(isArchived = true, isMuted = true) }
                            onBack()
                        }) { Text(strings.blockAndReport, color = chatColors.danger) }
                        TextButton(onClick = { onUpdateChat { it.copy(isUnknownSender = false) } }) {
                            Text(strings.trustSender, color = chatColors.primaryAccent)
                        }
                    }
                }
            }
        }

        // Messages area with subtle wallpaper
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            ChatWallpaperCanvas(modifier = Modifier.fillMaxSize())
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "e2ee_banner") {
                    Surface(
                        color = chatColors.systemBubbleBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Shield, null, tint = chatColors.primaryAccent, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                strings.e2eeBanner,
                                style = MaterialTheme.typography.labelSmall,
                                color = chatColors.subtitle,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (chat.disappearingHours > 0) {
                    item(key = "disappearing_chip") {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(color = chatColors.systemBubbleBg, shape = RoundedCornerShape(50)) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Timer, null, modifier = Modifier.size(13.dp), tint = chatColors.subtitle)
                                    Spacer(Modifier.width(4.dp))
                                    Text("${strings.disappearingMsgs}: ${chat.disappearingHours}h", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                                }
                            }
                        }
                    }
                }

                val displayedMsgs = if (inChatQuery.isBlank()) messages else messages.filter { it.body.contains(inChatQuery, ignoreCase = true) }
                items(displayedMsgs, key = { it.id }) { msg ->
                    if (msg.type == "system") {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(color = chatColors.systemBubbleBg, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    msg.body,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = chatColors.subtitle,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    } else {
                        MessageBubbleRow(
                            msg = msg,
                            isGroup = chat.type == "group",
                            strings = strings,
                            onTap = {
                                if (msg.isViewOnce && !msg.isViewOnceOpened) {
                                    viewOnceViewerMsg = msg
                                    onOpenViewOnce(msg.id)
                                } else {
                                    selectedMsgForMenu = msg
                                }
                            },
                            onLongPress = { selectedMsgForMenu = msg },
                            onReactionTap = { emoji -> onToggleReaction(msg.id, emoji) },
                            onVotePoll = { optId -> onVotePoll(msg.id, optId) },
                            onRsvpEvent = { choice -> onRsvpEvent(msg.id, choice) }
                        )
                    }
                }
            }
        }

        // Reply / Edit preview strip
        AnimatedVisibility(visible = replyTarget != null || editingTarget != null) {
            Surface(color = chatColors.composerBg, modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp), shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.width(4.dp).height(34.dp).clip(RoundedCornerShape(2.dp)).background(chatColors.primaryAccent))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (editingTarget != null) strings.edit else "${strings.reply}: ${replyTarget?.senderName.orEmpty()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = chatColors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = editingTarget?.body ?: replyTarget?.body.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = chatColors.subtitle
                        )
                    }
                    IconButton(onClick = { replyTarget = null; editingTarget = null; composerText = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                    }
                }
            }
        }

        // Smart / Quick Replies popup (Unit 20)
        val matchingQuickReplies = remember(composerText, quickReplies) {
            if (composerText.startsWith("/")) {
                val q = composerText.removePrefix("/").lowercase()
                quickReplies.filter { q.isBlank() || it.shortcut.lowercase().contains(q) }
            } else emptyList()
        }
        AnimatedVisibility(visible = matchingQuickReplies.isNotEmpty()) {
            Surface(color = chatColors.composerBg, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                    matchingQuickReplies.take(4).forEach { qr ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { composerText = qr.text }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("/${qr.shortcut}", color = chatColors.primaryAccent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.width(8.dp))
                            Text(qr.text, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Smart Gemini Reply Suggestions strip (Unit 19)
        AnimatedVisibility(visible = smartRepliesList.isNotEmpty() && !chat.isRestricted) {
            Surface(color = chatColors.composerBg, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    smartRepliesList.take(3).forEach { s ->
                        Surface(
                            color = chatColors.chipSelectedBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable {
                                composerText = s
                                smartRepliesList = emptyList()
                            }
                        ) {
                            Text(s, style = MaterialTheme.typography.labelSmall, color = chatColors.primaryAccent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                        }
                    }
                }
            }
        }

        // Quick emoji + Stickers/AI bar
        AnimatedVisibility(visible = showEmojiRow) {
            Surface(color = chatColors.composerBg, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("😀", "❤️", "🔥", "👍", "😂", "🙏", "🎉", "✨").forEach { e ->
                            Text(
                                text = e,
                                fontSize = 24.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { composerText += e }
                                    .padding(6.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { showStickersSheet = true; showEmojiRow = false }) {
                            Text(t("الملصقات و GIF", "Stickers & GIF"), style = MaterialTheme.typography.labelSmall)
                        }
                        if (!chat.isRestricted && onRequestSmartReplies != null) {
                            OutlinedButton(onClick = {
                                val last = messages.lastOrNull()?.body ?: return@OutlinedButton
                                onRequestSmartReplies(last) { ok, list, err ->
                                    if (ok) smartRepliesList = list else aiSummaryDialog = err
                                }
                                showEmojiRow = false
                            }) {
                                Text(t("ردود Gemini", "Smart Replies"), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        if (!chat.isRestricted && composerText.isNotBlank() && onRequestRewrite != null) {
                            OutlinedButton(onClick = {
                                onRequestRewrite(composerText, "polite") { ok, txt ->
                                    if (ok) composerText = txt else aiSummaryDialog = txt
                                }
                            }) {
                                Text(t("تحسين النص", "Rewrite"), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Composer Input Bar (WhatsApp modern rounded pill + green mic/send circle)
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Surface(
                color = chatColors.composerBg,
                shape = RoundedCornerShape(28.dp),
                tonalElevation = 1.dp,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showEmojiRow = !showEmojiRow }) {
                        Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = "Emoji", tint = chatColors.subtitle)
                    }
                    TextField(
                        value = composerText,
                        onValueChange = { composerText = it },
                        placeholder = { Text(strings.messageHint, color = chatColors.subtitle) },
                        maxLines = 4,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f).testTag("chat_composer_input")
                    )
                    IconButton(onClick = { viewOnceArmed = !viewOnceArmed }) {
                        Icon(
                            Icons.Rounded.LooksOne,
                            contentDescription = strings.viewOnce,
                            tint = if (viewOnceArmed) chatColors.primaryAccent else chatColors.subtitle
                        )
                    }
                    IconButton(onClick = { showAttachSheet = true }, modifier = Modifier.testTag("chat_attach_btn")) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = "Attach", tint = chatColors.subtitle)
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(chatColors.primaryAccent)
                    .clickable {
                        if (composerText.isNotBlank()) {
                            val targetEdit = editingTarget
                            if (targetEdit != null) {
                                onEditMessage(targetEdit.id, composerText.trim())
                                editingTarget = null
                            } else {
                                onSendMessage(
                                    composerText.trim(),
                                    "text",
                                    "",
                                    replyTarget?.id.orEmpty(),
                                    replyTarget?.body?.take(50).orEmpty(),
                                    viewOnceArmed,
                                    0L
                                )
                                replyTarget = null
                                viewOnceArmed = false
                            }
                            composerText = ""
                        } else {
                            // Instant voice note quick record
                            onSendMessage(
                                strings.voiceNote,
                                "voice",
                                JSONObject()
                                    .put("durationSec", 14)
                                    .put("transcript", "رسالة صوتية مسجلة من ديجيتال شات")
                                    .toString(),
                                "", "", false, 0L
                            )
                        }
                    }
                    .testTag("chat_send_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (composerText.isNotBlank()) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                    contentDescription = if (composerText.isNotBlank()) strings.send else strings.voiceNote,
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
    }

    if (showStickersSheet) {
        StickersAndGifSheet(
            stickers = stickers,
            isRtl = isRtl,
            onDismiss = { showStickersSheet = false },
            onPickSticker = { s ->
                onSendMessage("${s.emoji} ${s.label}", "text", "", "", "", false, 0L)
            },
            onPickGif = { gif ->
                onSendMessage("[GIF] $gif", "text", "", "", "", false, 0L)
            },
            onToggleFavorite = onToggleStickerFavorite,
            onCreateSticker = onCreateSticker
        )
    }

    if (showThreadsDialog) {
        var newTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showThreadsDialog = false },
            title = { Text(t("الخيوط الفرعية للمجموعة (Threads)", "Group Threads")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    threads.forEach { thr ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(thr.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text("${thr.lastMessage} (${thr.replyCount})", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text(t("عنوان خيط جديد", "New thread title")) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTitle.isNotBlank()) {
                        onCreateThread(newTitle, t("تم فتح خيط جديد للنقاش", "Thread started"))
                        newTitle = ""
                    }
                }) { Text(t("إنشاء", "Create")) }
            },
            dismissButton = { TextButton(onClick = { showThreadsDialog = false }) { Text(strings.close) } }
        )
    }

    aiSummaryDialog?.let { text ->
        AlertDialog(
            onDismissRequest = { aiSummaryDialog = null },
            title = { Text(t("ملخص Gemini الذكي", "Gemini AI")) },
            text = { Text(text, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { aiSummaryDialog = null; onOpenAiAssistant() }) {
                    Text(t("فتح المساعد", "Open Assistant"))
                }
            },
            dismissButton = { TextButton(onClick = { aiSummaryDialog = null }) { Text(strings.close) } }
        )
    }

    // Message Action Sheet
    selectedMsgForMenu?.let { msg ->
        ModalBottomSheet(onDismissRequest = { selectedMsgForMenu = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("❤️", "👍", "😂", "😮", "😢", "🙏", "🔥").forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 26.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    onToggleReaction(msg.id, emoji)
                                    selectedMsgForMenu = null
                                }
                                .padding(6.dp)
                        )
                    }
                }
                ActionSheetRow(Icons.AutoMirrored.Rounded.Send, strings.reply) { replyTarget = msg; selectedMsgForMenu = null }
                ActionSheetRow(Icons.AutoMirrored.Rounded.Send, strings.forward) { onForwardRequest(msg); selectedMsgForMenu = null }
                ActionSheetRow(Icons.Rounded.Star, if (msg.isStarred) strings.unstar else strings.star) { onToggleStar(msg.id); selectedMsgForMenu = null }
                ActionSheetRow(Icons.Rounded.PushPin, if (msg.isPinned) strings.unpin else strings.pin) { onTogglePin(msg.id); selectedMsgForMenu = null }
                ActionSheetRow(Icons.Rounded.Shield, strings.keepInChat) { onToggleKeep(msg.id); selectedMsgForMenu = null }
                ActionSheetRow(Icons.Rounded.Description, strings.translate) {
                    onTranslate(msg.id, if (strings.code == "ar") "الترجمة: ${msg.body}" else "Translated: ${msg.body}")
                    selectedMsgForMenu = null
                }
                ActionSheetRow(Icons.Rounded.Edit, strings.copy) { onCopyText(msg.body); selectedMsgForMenu = null }
                if (msg.isFromMe && !msg.isDeletedForAll && (System.currentTimeMillis() - msg.createdAt <= 15 * 60_000L)) {
                    ActionSheetRow(Icons.Rounded.Edit, strings.edit) {
                        editingTarget = msg
                        composerText = msg.body
                        selectedMsgForMenu = null
                    }
                }
                ActionSheetRow(Icons.Rounded.Close, strings.deleteForMe) { onDeleteMessage(msg.id, false); selectedMsgForMenu = null }
                if (msg.isFromMe && !msg.isDeletedForAll) {
                    ActionSheetRow(Icons.Rounded.Close, strings.deleteForAll, tint = chatColors.danger) {
                        onDeleteMessage(msg.id, true)
                        selectedMsgForMenu = null
                    }
                }
            }
        }
    }

    // Attachment Sheet
    if (showAttachSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    AttachGridItem(Icons.Rounded.PhotoLibrary, strings.gallery, Color(0xFF7C3AED)) {
                        showAttachSheet = false
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    AttachGridItem(Icons.Rounded.Poll, strings.poll, Color(0xFFF59E0B)) {
                        showAttachSheet = false; showPollDialog = true
                    }
                    AttachGridItem(Icons.Rounded.Event, strings.event, Color(0xFFEC4899)) {
                        showAttachSheet = false; showEventDialog = true
                    }
                    AttachGridItem(Icons.Rounded.Schedule, strings.scheduleMessage, Color(0xFF0EA5E9)) {
                        showAttachSheet = false; showScheduleDialog = true
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    AttachGridItem(Icons.Rounded.Description, strings.document, Color(0xFF4F46E5)) {
                        showAttachSheet = false
                        onSendMessage("DigitalChat_Specs.pdf", "document", "", "", "", false, 0L)
                    }
                    AttachGridItem(Icons.Rounded.PinDrop, strings.location, Color(0xFF10B981)) {
                        showAttachSheet = false
                        onSendMessage("30.0444, 31.2357", "location", "", "", "", false, 0L)
                    }
                    AttachGridItem(Icons.Rounded.Contacts, strings.contactCard, Color(0xFF2563EB)) {
                        showAttachSheet = false
                        onSendMessage("سارة علي • @sara_dev", "contact", "", "", "", false, 0L)
                    }
                    AttachGridItem(Icons.Rounded.Videocam, strings.videoNote, Color(0xFF14B8A6)) {
                        showAttachSheet = false
                        onSendMessage("${strings.videoNote} • 0:15", "video_note", JSONObject().put("durationSec", 15).put("drawable", "img_status_coffee").toString(), "", "", false, 0L)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showPollDialog) {
        CreatePollDialog(strings, onDismiss = { showPollDialog = false }) { q, opts, multi, anon ->
            val arr = JSONArray()
            opts.forEachIndexed { idx, t -> arr.put(JSONObject().put("id", "p$idx").put("text", t).put("votes", 0)) }
            val extra = JSONObject().put("options", arr).put("multiple", multi).put("anonymous", anon).put("myVotes", JSONArray()).toString()
            onSendMessage(q, "poll", extra, "", "", false, 0L)
            showPollDialog = false
        }
    }

    if (showEventDialog) {
        CreateEventDialog(strings, onDismiss = { showEventDialog = false }) { title, dateStr, loc ->
            val extra = JSONObject().put("date", dateStr).put("location", loc).put("going", 1).put("maybe", 0).put("notGoing", 0).put("myRsvp", "going").toString()
            onSendMessage(title, "event", extra, "", "", false, 0L)
            showEventDialog = false
        }
    }

    if (showScheduleDialog) {
        ScheduleMessageDialog(strings, onDismiss = { showScheduleDialog = false }) { text, minutes ->
            onSendMessage(text, "text", "", "", "", false, System.currentTimeMillis() + minutes * 60_000L)
            showScheduleDialog = false
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(strings.deleteForMe) },
            text = { Text(strings.starredMessages) },
            confirmButton = {
                TextButton(onClick = { onClearChat(true); showClearConfirm = false }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text(strings.cancel) }
            }
        )
    }

    viewOnceViewerMsg?.let { vo ->
        AlertDialog(
            onDismissRequest = { viewOnceViewerMsg = null },
            title = { Text(strings.viewOnce) },
            text = { Text(vo.body) },
            confirmButton = { TextButton(onClick = { viewOnceViewerMsg = null }) { Text(strings.close) } }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleRow(
    msg: MessageEntity,
    isGroup: Boolean,
    strings: AppStrings,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onReactionTap: (String) -> Unit,
    onVotePoll: (String) -> Unit,
    onRsvpEvent: (String) -> Unit
) {
    val chatColors = LocalChatColors.current
    val bubbleBg = if (msg.isFromMe) chatColors.outgoingBubble else chatColors.incomingBubble
    val textColor = if (msg.isFromMe) chatColors.outgoingText else chatColors.incomingText
    val shape = if (msg.isFromMe)
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    else
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = bubbleBg,
            shape = shape,
            tonalElevation = 1.dp,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .combinedClickable(onClick = onTap, onLongClick = onLongPress)
        ) {
            Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
                if (isGroup && !msg.isFromMe) {
                    Text(
                        text = msg.senderName,
                        style = MaterialTheme.typography.labelMedium,
                        color = chatColors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (msg.isForwarded) {
                    Text(
                        text = "↪ ${strings.forward}",
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = chatColors.subtitle
                    )
                }
                if (msg.replyPreview.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = if (chatColors.isDark) 0.25f else 0.06f))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.width(3.dp).height(26.dp).background(chatColors.primaryAccent))
                        Spacer(Modifier.width(6.dp))
                        Text(msg.replyPreview, style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                when {
                    msg.isDeletedForAll -> Text(
                        text = "🚫 ${strings.deletedMsg}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = chatColors.subtitle
                    )
                    msg.isViewOnce -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Icon(Icons.Rounded.LooksOne, null, tint = if (msg.isViewOnceOpened) chatColors.subtitle else chatColors.primaryAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (msg.isViewOnceOpened) "Opened" else strings.viewOnce,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic
                        )
                    }
                    msg.type == "poll" -> PollBubbleContent(msg, strings, onVotePoll)
                    msg.type == "event" -> EventBubbleContent(msg, strings, onRsvpEvent)
                    msg.type == "voice" -> VoiceNoteBubbleContent(msg, strings)
                    msg.type == "video_note" -> VideoNoteBubbleContent(msg)
                    msg.type == "location" -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                        Icon(Icons.Rounded.PinDrop, null, tint = chatColors.primaryAccent)
                        Spacer(Modifier.width(6.dp))
                        Text("${strings.location}: ${msg.body}", style = MaterialTheme.typography.bodyMedium)
                    }
                    msg.type == "contact" -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                        Icon(Icons.Rounded.Contacts, null, tint = chatColors.primaryAccent)
                        Spacer(Modifier.width(6.dp))
                        Text(msg.body, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                    msg.type == "document" -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                        Icon(Icons.Rounded.Description, null, tint = Color(0xFF4F46E5))
                        Spacer(Modifier.width(6.dp))
                        Text(msg.body, style = MaterialTheme.typography.bodyMedium)
                    }
                    else -> {
                        Text(
                            text = formatWhatsAppText(msg.body, chatColors.primaryAccent),
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor
                        )
                        if (msg.translatedBody.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = msg.translatedBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = chatColors.subtitle,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (msg.isKept) Icon(Icons.Rounded.Shield, null, tint = chatColors.subtitle, modifier = Modifier.size(12.dp))
                    if (msg.isPinned) Icon(Icons.Rounded.PushPin, null, tint = chatColors.subtitle, modifier = Modifier.size(12.dp))
                    if (msg.isStarred) Icon(Icons.Rounded.Star, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(12.dp))
                    if (msg.isEdited) Text(strings.edited, style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle, fontSize = 10.sp)
                    Text(formatTimeShort(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle, fontSize = 10.5.sp)
                    if (msg.isFromMe) MessageStatusTicks(msg.status, size = 14.dp)
                }
            }
        }

        // Tappable reactions pills
        if (msg.reactions.isNotBlank()) {
            Row(
                modifier = Modifier.padding(top = 2.dp, start = 6.dp, end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                msg.reactions.split("|").filter { it.contains(":") }.forEach { entry ->
                    val parts = entry.split(":")
                    val emoji = parts[0]
                    val count = parts.getOrNull(1)?.toIntOrNull() ?: 1
                    val mine = msg.myReactions.split(",").contains(emoji)
                    Surface(
                        color = if (mine) chatColors.primaryAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .border(
                                width = if (mine) 1.dp else 0.dp,
                                color = if (mine) chatColors.primaryAccent else Color.Transparent,
                                shape = RoundedCornerShape(50)
                            )
                            .clip(RoundedCornerShape(50))
                            .clickable { onReactionTap(emoji) }
                    ) {
                        Text(
                            text = "$emoji $count",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PollBubbleContent(msg: MessageEntity, strings: AppStrings, onVote: (String) -> Unit) {
    val chatColors = LocalChatColors.current
    val json = remember(msg.extraData) { runCatching { JSONObject(msg.extraData) }.getOrNull() }
    val options = json?.optJSONArray("options") ?: JSONArray()
    val myVotesArr = json?.optJSONArray("myVotes") ?: JSONArray()
    val myVotes = remember(msg.extraData) {
        buildSet { for (i in 0 until myVotesArr.length()) add(myVotesArr.getString(i)) }
    }
    var totalVotes = 0
    for (i in 0 until options.length()) totalVotes += options.getJSONObject(i).optInt("votes", 0)

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Poll, null, tint = chatColors.primaryAccent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(msg.body, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        for (i in 0 until options.length()) {
            val o = options.getJSONObject(i)
            val id = o.optString("id")
            val text = o.optString("text")
            val votes = o.optInt("votes", 0)
            val checked = myVotes.contains(id)
            val frac = if (totalVotes > 0) votes.toFloat() / totalVotes else 0f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onVote(id) }
                    .padding(vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (checked) "☑" else "☐", color = chatColors.primaryAccent, fontSize = 15.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text("$votes", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                }
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { frac },
                    color = chatColors.primaryAccent,
                    trackColor = chatColors.primaryAccent.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                )
            }
        }
        Text(
            "$totalVotes ${strings.votesLabel}" + if (json?.optBoolean("multiple") == true) " • ${strings.multipleAnswers}" else "",
            style = MaterialTheme.typography.labelSmall,
            color = chatColors.subtitle
        )
    }
}

@Composable
private fun EventBubbleContent(msg: MessageEntity, strings: AppStrings, onRsvp: (String) -> Unit) {
    val chatColors = LocalChatColors.current
    val json = remember(msg.extraData) { runCatching { JSONObject(msg.extraData) }.getOrNull() }
    val date = json?.optString("date", "").orEmpty()
    val loc = json?.optString("location", "").orEmpty()
    val myRsvp = json?.optString("myRsvp", "").orEmpty()
    val going = json?.optInt("going", 0) ?: 0
    val maybe = json?.optInt("maybe", 0) ?: 0

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Event, null, tint = Color(0xFFEC4899), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(msg.body, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        if (date.isNotBlank()) Text("🗓 $date", style = MaterialTheme.typography.bodySmall, color = chatColors.subtitle)
        if (loc.isNotBlank()) Text("📍 $loc", style = MaterialTheme.typography.bodySmall, color = chatColors.subtitle)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RsvpChip("${strings.rsvpGoing} ($going)", myRsvp == "going") { onRsvp("going") }
            RsvpChip("${strings.rsvpMaybe} ($maybe)", myRsvp == "maybe") { onRsvp("maybe") }
            RsvpChip(strings.rsvpNotGoing, myRsvp == "notGoing") { onRsvp("notGoing") }
        }
    }
}

@Composable
private fun RsvpChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalChatColors.current
    Surface(
        color = if (selected) colors.primaryAccent else colors.chipUnselectedBg,
        shape = RoundedCornerShape(50),
        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun VoiceNoteBubbleContent(msg: MessageEntity, strings: AppStrings) {
    val chatColors = LocalChatColors.current
    val json = remember(msg.extraData) { runCatching { JSONObject(msg.extraData) }.getOrNull() }
    val duration = json?.optInt("durationSec", 18) ?: 18
    val transcript = json?.optString("transcript", "").orEmpty()
    var playing by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var showTranscript by remember { mutableStateOf(false) }

    Column(modifier = Modifier.widthIn(min = 210.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { playing = !playing }) {
                Icon(
                    if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play voice",
                    tint = chatColors.primaryAccent
                )
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(10, 18, 26, 14, 22, 30, 16, 12, 24, 20, 15, 28, 12, 18).forEachIndexed { idx, h ->
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(h.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (idx < 6 || playing) chatColors.primaryAccent else chatColors.subtitle.copy(alpha = 0.4f))
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Surface(
                color = chatColors.primaryAccent.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable {
                    speed = when (speed) { 1f -> 1.5f; 1.5f -> 2f; else -> 1f }
                }
            ) {
                Text("${if (speed == 1f) "1" else speed}×", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(formatDuration(duration), style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
            if (transcript.isNotBlank()) {
                Text(
                    strings.transcript,
                    style = MaterialTheme.typography.labelSmall,
                    color = chatColors.primaryAccent,
                    modifier = Modifier.clickable { showTranscript = !showTranscript }
                )
            }
        }
        AnimatedVisibility(visible = showTranscript && transcript.isNotBlank()) {
            Text(
                transcript,
                style = MaterialTheme.typography.bodySmall,
                color = chatColors.subtitle,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun VideoNoteBubbleContent(msg: MessageEntity) {
    val chatColors = LocalChatColors.current
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_status_coffee) else null
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .border(3.dp, chatColors.primaryAccent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = R.drawable.img_status_coffee,
            contentDescription = msg.body,
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun ActionSheetRow(icon: ImageVector, label: String, tint: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}

@Composable
private fun AttachGridItem(icon: ImageVector, label: String, bg: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick).padding(6.dp)) {
        Box(
            modifier = Modifier.size(54.dp).clip(CircleShape).background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
