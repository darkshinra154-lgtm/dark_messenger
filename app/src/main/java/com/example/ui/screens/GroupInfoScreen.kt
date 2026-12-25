package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatEntity
import com.example.i18n.AppStrings
import com.example.ui.components.AvatarBadge
import com.example.ui.components.DeterministicQrCode
import com.example.ui.theme.LocalChatColors

@Composable
fun GroupInfoScreen(
    chat: ChatEntity,
    strings: AppStrings,
    onBack: () -> Unit,
    onUpdateChat: ((ChatEntity) -> ChatEntity) -> Unit,
    onCopyInvite: (String) -> Unit,
    onCloneGroup: () -> Unit
) {
    BackHandler(onBack = onBack)
    val chatColors = LocalChatColors.current

    val memberTags = chat.memberTagsJson.split("|").filter { it.contains(":") }.map {
        val p = it.split(":")
        p[0] to p.getOrElse(1) { "" }
    }
    val joinRequests = chat.joinRequestsJson.split("|").filter { it.contains(":") }.map {
        val p = it.split(":")
        Triple(p[0], p.getOrElse(1) { "" }, p.getOrElse(2) { "" })
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = chatColors.topBarBg, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars).fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back) }
                Text(strings.groupInfo, style = MaterialTheme.typography.titleLarge)
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    AvatarBadge(chat.avatarInitials, chat.avatarColorIndex, size = 84.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(chat.title, style = MaterialTheme.typography.headlineSmall)
                    Text("${chat.memberCount} ${strings.members} • ${chat.onlineCount} ${strings.online}", style = MaterialTheme.typography.bodySmall, color = chatColors.primaryAccent)
                    if (chat.description.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(chat.description, style = MaterialTheme.typography.bodyMedium, color = chatColors.subtitle)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onCloneGroup) { Text(strings.groupFromExisting) }
                }
            }

            // Invite Link + QR
            item {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        DeterministicQrCode(chat.inviteCode.ifBlank { chat.id }, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.inviteLink, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("digitalchat.local/join/${chat.inviteCode.ifBlank { "DC" }}", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                        }
                        IconButton(onClick = { onCopyInvite("https://digitalchat.local/join/${chat.inviteCode}") }) {
                            Icon(Icons.Rounded.Link, contentDescription = strings.copy, tint = chatColors.primaryAccent)
                        }
                    }
                }
            }

            // Group Permissions
            item {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(strings.groupPermissions, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        PermRow("Send Messages (All)", chat.permSendAll) { v -> onUpdateChat { it.copy(permSendAll = v) } }
                        PermRow("Edit Group Settings", chat.permEditAll) { v -> onUpdateChat { it.copy(permEditAll = v) } }
                        PermRow("Add Other Members", chat.permAddAll) { v -> onUpdateChat { it.copy(permAddAll = v) } }
                        PermRow("Approve New Members", chat.permApproveNew) { v -> onUpdateChat { it.copy(permApproveNew = v) } }
                        PermRow("Pin Messages (All)", chat.permPinAll) { v -> onUpdateChat { it.copy(permPinAll = v) } }
                        PermRow(strings.sendMessageHistory, chat.permSendHistory) { v -> onUpdateChat { it.copy(permSendHistory = v) } }
                        if (chat.permSendHistory) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(25, 50, 75, 100).forEach { count ->
                                    androidx.compose.material3.FilterChip(
                                        selected = count == 50,
                                        onClick = { onCopyInvite("History window set to last $count messages") },
                                        label = { Text("$count") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Join Requests
            if (joinRequests.isNotEmpty()) {
                item {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("${strings.joinRequests} (${joinRequests.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            joinRequests.forEach { (id, name, reason) ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    AvatarBadge(name.take(2), name.hashCode(), size = 38.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(reason, style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                                    }
                                    Button(
                                        onClick = {
                                            val remaining = joinRequests.filterNot { it.first == id }.joinToString("|") { "${it.first}:${it.second}:${it.third}" }
                                            onUpdateChat { it.copy(joinRequestsJson = remaining, memberCount = it.memberCount + 1) }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = chatColors.primaryAccent),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text(strings.approve, style = MaterialTheme.typography.labelSmall) }
                                    Spacer(Modifier.width(4.dp))
                                    OutlinedButton(
                                        onClick = {
                                            val remaining = joinRequests.filterNot { it.first == id }.joinToString("|") { "${it.first}:${it.second}:${it.third}" }
                                            onUpdateChat { it.copy(joinRequestsJson = remaining) }
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text(strings.reject, style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                        }
                    }
                }
            }

            // Member Tags
            if (memberTags.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.members, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        memberTags.forEachIndexed { idx, (name, tag) ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                AvatarBadge(name.take(2), idx, size = 40.dp, isOnline = idx < 2)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(tag, style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                                }
                                if (idx == 0) {
                                    Surface(color = chatColors.primaryAccent.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                                        Text(strings.creator, style = MaterialTheme.typography.labelSmall, color = chatColors.primaryAccent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                } else if (idx == 1) {
                                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                                        Text(strings.admin, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = chatColors.divider.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
