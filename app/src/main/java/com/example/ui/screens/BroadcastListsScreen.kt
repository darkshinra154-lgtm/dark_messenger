package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BroadcastListEntity
import com.example.data.local.ChatEntity
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BroadcastListsScreen(
    broadcasts: List<BroadcastListEntity>,
    chats: List<ChatEntity>,
    isRtl: Boolean,
    onBack: () -> Unit,
    onCreateBroadcast: (name: String, recipients: List<String>) -> Unit,
    onSendBroadcast: (item: BroadcastListEntity, message: String, targetChatIds: List<String>) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    var showCreate by remember { mutableStateOf(false) }
    var sendTarget by remember { mutableStateOf<BroadcastListEntity?>(null) }

    fun t(ar: String, en: String) = if (isRtl) ar else en
    val directChats = remember(chats) { chats.filter { it.type == "direct" } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("قوائم الرسائل الجماعية", "Broadcast Lists"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("broadcasts_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = t("رجوع", "Back"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.topBarBg)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreate = true },
                containerColor = colors.primaryAccent,
                contentColor = colors.badgeText,
                modifier = Modifier.testTag("create_broadcast_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = t("قائمة جديدة", "New list"))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    t("أرسل رسالة واحدة لحتى 256 مستلم بشكل فردي دون إنشاء مجموعة.", "Send one message individually to up to 256 recipients without creating a group."),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.subtitle
                )
            }

            items(broadcasts, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.cardElevated),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.primaryAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = colors.primaryAccent)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    t("${item.recipientsCount}/256 مستلم", "${item.recipientsCount}/256 recipients"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.subtitle
                                )
                            }
                            if (item.lastSentAt > 0L) {
                                Text(formatTimeShort(item.lastSentAt), style = MaterialTheme.typography.labelSmall, color = colors.subtitle)
                            }
                        }
                        if (item.recipientsSummary.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                item.recipientsSummary.replace("|", " • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.subtitle,
                                maxLines = 2
                            )
                        }
                        if (item.lastMessage.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(t("آخر رسالة: ", "Last sent: ") + item.lastMessage, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { sendTarget = item },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(t("إرسال رسالة جماعية", "Send Broadcast"))
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        val selected = remember { mutableStateListOf<String>() }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(t("قائمة بث جديدة", "New Broadcast List")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(t("اسم القائمة", "List name")) }, singleLine = true)
                    Text(t("اختر المستلمين:", "Select recipients:"), style = MaterialTheme.typography.labelLarge)
                    directChats.take(6).forEach { c ->
                        val checked = selected.contains(c.title)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { on -> if (on) selected.add(c.title) else selected.remove(c.title) }
                            )
                            Text(c.title, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onCreateBroadcast(name, if (selected.isEmpty()) directChats.take(2).map { it.title } else selected.toList())
                        showCreate = false
                    }
                }) { Text(t("إنشاء", "Create")) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    sendTarget?.let { list ->
        var msg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { sendTarget = null },
            title = { Text(t("إرسال إلى ${list.name}", "Send to ${list.name}")) },
            text = {
                OutlinedTextField(
                    value = msg,
                    onValueChange = { msg = it },
                    label = { Text(t("نص الرسالة", "Broadcast message")) },
                    minLines = 2,
                    maxLines = 5
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (msg.isNotBlank()) {
                        val recipientNames = list.recipientsSummary.split("|").toSet()
                        val ids = directChats.filter { it.title in recipientNames }.map { it.id }
                            .ifEmpty { directChats.take(2).map { it.id } }
                        onSendBroadcast(list, msg.trim(), ids)
                        sendTarget = null
                    }
                }) { Text(t("إرسال الآن", "Send Now")) }
            },
            dismissButton = { TextButton(onClick = { sendTarget = null }) { Text(t("إلغاء", "Cancel")) } }
        )
    }
}
