package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogItemEntity
import com.example.data.local.ChannelEntity
import com.example.data.local.ChatEntity
import com.example.data.local.MessageEntity
import com.example.ui.components.AvatarBadge
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GlobalSearchScreen(
    chats: List<ChatEntity>,
    channels: List<ChannelEntity>,
    catalog: List<CatalogItemEntity>,
    starredMessages: List<MessageEntity>,
    recentSearches: List<String>,
    isRtl: Boolean,
    onBack: () -> Unit,
    onAddRecent: (String) -> Unit,
    onClearRecents: () -> Unit,
    onOpenChat: (ChatEntity) -> Unit,
    onOpenChannel: (ChannelEntity) -> Unit,
    onOpenBusiness: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf("All") }

    fun t(ar: String, en: String) = if (isRtl) ar else en
    val tabs = listOf(
        "All" to t("الكل", "All"),
        "Chats" to t("المحادثات", "Chats"),
        "Messages" to t("الرسائل", "Messages"),
        "Contacts" to t("جهات الاتصال", "Contacts"),
        "Channels" to t("القنوات", "Channels"),
        "Business" to t("الأعمال", "Business")
    )

    val q = query.trim().lowercase()
    val matchChats = remember(chats, q) {
        if (q.isBlank()) chats.take(4) else chats.filter {
            it.title.lowercase().contains(q) || it.lastMessageText.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
        }
    }
    val matchContacts = remember(chats, q) {
        val directs = chats.filter { it.type == "direct" }
        if (q.isBlank()) directs.take(3) else directs.filter { it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) }
    }
    val matchChannels = remember(channels, q) {
        if (q.isBlank()) channels.take(3) else channels.filter {
            it.name.lowercase().contains(q) || it.handle.lowercase().contains(q) || it.description.lowercase().contains(q)
        }
    }
    val matchMessages = remember(starredMessages, q) {
        if (q.isBlank()) starredMessages.take(3) else starredMessages.filter { it.body.lowercase().contains(q) }
    }
    val matchBiz = remember(catalog, q) {
        if (q.isBlank()) catalog.take(3) else catalog.filter {
            it.name.lowercase().contains(q) || it.description.lowercase().contains(q)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("البحث الشامل", "Global Search"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("global_search_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = t("رجوع", "Back"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.topBarBg)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(t("ابحث في المحادثات والرسائل والقنوات والمنتجات...", "Search chats, messages, channels, products...")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = t("مسح", "Clear"))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("global_search_input")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { (key, label) ->
                    FilterChip(
                        selected = activeTab == key,
                        onClick = { activeTab = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.chipSelectedBg,
                            selectedLabelColor = colors.primaryAccent
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (q.isBlank() && recentSearches.isNotEmpty()) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("عمليات البحث الأخيرة", "Recent Searches"), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearRecents) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t("مسح", "Clear"))
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            recentSearches.forEach { rec ->
                                AssistChip(onClick = { query = rec }, label = { Text(rec) })
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = colors.divider)
                    }
                }

                if (activeTab == "All" || activeTab == "Chats") {
                    if (matchChats.isNotEmpty()) {
                        item { Text(t("المحادثات", "Chats"), style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold) }
                        items(matchChats, key = { "gs_c_${it.id}" }) { c ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddRecent(query)
                                        onOpenChat(c)
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarBadge(c.avatarInitials, c.avatarColorIndex, size = 44.dp, isOnline = c.isOnline)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(c.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(c.lastMessageText, style = MaterialTheme.typography.bodySmall, color = colors.subtitle, maxLines = 1)
                                }
                                Text(formatTimeShort(c.lastMessageTime), style = MaterialTheme.typography.labelSmall, color = colors.subtitle)
                            }
                        }
                    }
                }

                if (activeTab == "Contacts") {
                    items(matchContacts, key = { "gs_ct_${it.id}" }) { c ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenChat(c) }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarBadge(c.avatarInitials, c.avatarColorIndex, size = 42.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(c.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(c.subtitle.ifBlank { "@${c.title.lowercase().replace(" ", "_")}" }, style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                            }
                        }
                    }
                }

                if (activeTab == "All" || activeTab == "Messages") {
                    if (matchMessages.isNotEmpty()) {
                        item { Text(t("رسائل مميزة ومطابقة", "Matched Messages"), style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold) }
                        items(matchMessages, key = { "gs_m_${it.id}" }) { m ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        chats.find { it.id == m.chatId }?.let(onOpenChat)
                                    }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(m.senderName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(m.body, style = MaterialTheme.typography.bodySmall, color = colors.subtitle, maxLines = 2)
                            }
                        }
                    }
                }

                if (activeTab == "All" || activeTab == "Channels") {
                    if (matchChannels.isNotEmpty()) {
                        item { Text(t("القنوات", "Channels"), style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold) }
                        items(matchChannels, key = { "gs_ch_${it.id}" }) { ch ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenChannel(ch) }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Explore, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ch.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(ch.handle, style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                                }
                            }
                        }
                    }
                }

                if (activeTab == "All" || activeTab == "Business") {
                    if (matchBiz.isNotEmpty()) {
                        item { Text(t("منتجات الأعمال", "Business Catalog"), style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold) }
                        items(matchBiz, key = { "gs_b_${it.id}" }) { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenBusiness() }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = colors.subtitle, maxLines = 1)
                                }
                                Text("$${item.price}", style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
