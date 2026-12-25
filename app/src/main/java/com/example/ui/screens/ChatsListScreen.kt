package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChatEntity
import com.example.data.local.CustomListEntity
import com.example.data.sync.SyncUiState
import com.example.i18n.AppStrings
import com.example.ui.components.AvatarBadge
import com.example.ui.components.MessageStatusTicks
import com.example.ui.components.SyncStatusChip
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors

@Composable
fun ChatsListScreen(
    strings: AppStrings,
    chats: List<ChatEntity>,
    customLists: List<CustomListEntity>,
    syncState: SyncUiState,
    lockedUnlocked: Boolean,
    onOpenChat: (ChatEntity) -> Unit,
    onNewChatClick: () -> Unit,
    onSyncClick: () -> Unit,
    onOpenStarred: () -> Unit,
    onOpenScheduled: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestUnlockLocked: () -> Unit,
    onAddCustomList: () -> Unit,
    onCameraClick: () -> Unit,
    onOpenGlobalSearch: () -> Unit = {},
    onOpenCommunities: () -> Unit = {},
    onOpenBroadcasts: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    onOpenBusinessHub: () -> Unit = {},
    onOpenPlusHub: () -> Unit = {},
    onOpenParental: () -> Unit = {},
    isRtl: Boolean = true,
    modifier: Modifier = Modifier
) {
    val chatColors = LocalChatColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    var showArchived by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    val archivedCount = remember(chats) { chats.count { it.isArchived } }
    val lockedCount = remember(chats) { chats.count { it.isLocked } }

    val filteredChats = remember(chats, searchQuery, selectedFilter, showArchived, lockedUnlocked) {
        chats.filter { c ->
            val archiveMatch = if (showArchived) c.isArchived else !c.isArchived
            val lockMatch = if (selectedFilter == "locked") c.isLocked else !c.isLocked
            val searchMatch = searchQuery.isBlank() ||
                c.title.contains(searchQuery, ignoreCase = true) ||
                c.lastMessageText.contains(searchQuery, ignoreCase = true)
            val filterMatch = when (selectedFilter) {
                "all" -> true
                "unread" -> c.unreadCount > 0
                "favorites" -> c.isFavorite
                "groups" -> c.type == "group" || c.type == "community"
                "mentions" -> c.hasMention
                "locked" -> lockedUnlocked
                else -> c.customListIds.contains(selectedFilter)
            }
            archiveMatch && lockMatch && searchMatch && filterMatch
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // WhatsApp-style clean Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(chatColors.topBarBg)
                    .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showArchived) strings.archived else strings.appName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (chatColors.isDark) MaterialTheme.colorScheme.onBackground else chatColors.primaryAccent,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onOpenGlobalSearch, modifier = Modifier.testTag("global_search_btn")) {
                    Icon(Icons.Rounded.Search, contentDescription = if (isRtl) "بحث شامل" else "Global Search", tint = MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = onCameraClick, modifier = Modifier.testTag("camera_shortcut_btn")) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = strings.gallery, tint = MaterialTheme.colorScheme.onSurface)
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.testTag("chats_overflow_btn")) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text(strings.newGroup) },
                            onClick = { menuExpanded = false; onNewChatClick() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isRtl) "المجتمعات" else "Communities") },
                            onClick = { menuExpanded = false; onOpenCommunities() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isRtl) "الرسائل الجماعية" else "Broadcast Lists") },
                            onClick = { menuExpanded = false; onOpenBroadcasts() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isRtl) "مساعد Gemini الذكي" else "Gemini AI Assistant") },
                            onClick = { menuExpanded = false; onOpenAiAssistant() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isRtl) "مركز الأعمال" else "Business Hub") },
                            onClick = { menuExpanded = false; onOpenBusinessHub() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isRtl) "ديجيتال شات بلس" else "Digital Chat Plus") },
                            onClick = { menuExpanded = false; onOpenPlusHub() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isRtl) "رقابة الوالدين" else "Parental Controls") },
                            onClick = { menuExpanded = false; onOpenParental() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.starredMessages) },
                            leadingIcon = { Icon(Icons.Rounded.Star, null) },
                            onClick = { menuExpanded = false; onOpenStarred() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.scheduledMessages) },
                            leadingIcon = { Icon(Icons.Rounded.Schedule, null) },
                            onClick = { menuExpanded = false; onOpenScheduled() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.settings) },
                            onClick = { menuExpanded = false; onOpenSettings() }
                        )
                    }
                }
            }

            // Smart Sync Status Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SyncStatusChip(
                    state = syncState.connectionState,
                    pendingCount = syncState.pendingCount,
                    strings = strings,
                    onClick = onSyncClick,
                    modifier = Modifier.testTag("sync_status_chip")
                )
            }

            // Pill Search Bar (WhatsApp 2026 look)
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchHint, style = MaterialTheme.typography.bodyMedium, color = chatColors.subtitle) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = chatColors.subtitle) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = chatColors.chipUnselectedBg,
                    unfocusedContainerColor = chatColors.chipUnselectedBg,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .height(50.dp)
                    .testTag("chats_search_input")
            )

            // Horizontal Filter Chips (Lists)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChipPill(strings.filterAll, selectedFilter == "all") { showArchived = false; selectedFilter = "all" }
                FilterChipPill(strings.filterUnread, selectedFilter == "unread") { showArchived = false; selectedFilter = "unread" }
                FilterChipPill(strings.filterFavorites, selectedFilter == "favorites") { showArchived = false; selectedFilter = "favorites" }
                FilterChipPill(strings.filterGroups, selectedFilter == "groups") { showArchived = false; selectedFilter = "groups" }
                FilterChipPill(strings.filterMentions, selectedFilter == "mentions") { showArchived = false; selectedFilter = "mentions" }
                customLists.forEach { list ->
                    FilterChipPill("${list.emoji} ${list.name}", selectedFilter == list.id) {
                        showArchived = false
                        selectedFilter = list.id
                    }
                }
                Surface(
                    color = chatColors.chipUnselectedBg,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onAddCustomList)
                        .testTag("add_custom_list_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = strings.customList, modifier = Modifier.size(16.dp), tint = chatColors.subtitle)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                // Locked chats banner
                if (lockedCount > 0 && !showArchived) {
                    item(key = "locked_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!lockedUnlocked) onRequestUnlockLocked()
                                    else selectedFilter = if (selectedFilter == "locked") "all" else "locked"
                                }
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .testTag("locked_chats_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = strings.lockedChats, tint = chatColors.primaryAccent, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(20.dp))
                            Text(strings.lockedChats, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text("$lockedCount", style = MaterialTheme.typography.labelMedium, color = chatColors.primaryAccent)
                        }
                    }
                }

                // Archived row
                if (archivedCount > 0 && selectedFilter == "all") {
                    item(key = "archived_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showArchived = !showArchived }
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .testTag("archived_chats_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Archive, contentDescription = strings.archived, tint = chatColors.subtitle, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(20.dp))
                            Text(
                                text = if (showArchived) "← ${strings.tabChats}" else strings.archived,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f)
                            )
                            if (!showArchived) {
                                Text("$archivedCount", style = MaterialTheme.typography.labelMedium, color = chatColors.primaryAccent)
                            }
                        }
                    }
                }

                if (filteredChats.isEmpty()) {
                    item(key = "empty_chats") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 72.dp, horizontal = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = chatColors.subtitle.copy(alpha = 0.45f),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (searchQuery.isNotBlank()) strings.emptySearch else strings.emptyChats,
                                color = chatColors.subtitle,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                } else {
                    items(filteredChats, key = { it.id }) { chat ->
                        ChatRowItem(chat = chat, strings = strings, onClick = { onOpenChat(chat) })
                    }
                }
            }
        }

        // Signature WhatsApp Floating Action Button
        FloatingActionButton(
            onClick = onNewChatClick,
            containerColor = chatColors.primaryAccent,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .testTag("new_chat_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.newChat, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalChatColors.current
    Surface(
        color = if (selected) colors.chipSelectedBg else colors.chipUnselectedBg,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colors.primaryAccent else colors.subtitle,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun ChatRowItem(chat: ChatEntity, strings: AppStrings, onClick: () -> Unit) {
    val colors = LocalChatColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("chat_item_${chat.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarBadge(
                initials = chat.avatarInitials,
                colorIndex = chat.avatarColorIndex,
                size = 52.dp,
                isOnline = chat.isOnline
            )
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chat.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatTimeShort(chat.lastMessageTime),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chat.unreadCount > 0) colors.primaryAccent else colors.subtitle
                    )
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (chat.draftText.isNotBlank()) {
                        Text(
                            text = "${strings.draftPrefix}${chat.draftText}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.primaryAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        if (chat.lastMessageFromMe) {
                            MessageStatusTicks(chat.lastMessageStatus, modifier = Modifier.padding(end = 4.dp))
                        }
                        Text(
                            text = chat.lastMessageText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.subtitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    AnimatedVisibility(visible = chat.hasMention) {
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(colors.primaryAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("@", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (chat.isMuted) {
                        Icon(
                            Icons.Rounded.VolumeOff,
                            contentDescription = "Muted",
                            tint = colors.subtitle,
                            modifier = Modifier.padding(start = 6.dp).size(16.dp)
                        )
                    }
                    if (chat.isPinned) {
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = "Pinned",
                            tint = colors.subtitle,
                            modifier = Modifier.padding(start = 6.dp).size(15.dp)
                        )
                    }
                    if (chat.unreadCount > 0) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.badgeBg)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.unreadCount.toString(),
                                color = colors.badgeText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            color = colors.divider.copy(alpha = 0.6f),
            modifier = Modifier.padding(start = 80.dp)
        )
    }
}
