package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatEntity
import com.example.data.local.MessageEntity
import com.example.i18n.AppStrings
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors

@Composable
fun CreatePollDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onCreate: (question: String, options: List<String>, multiple: Boolean, anonymous: Boolean) -> Unit
) {
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    var multi by remember { mutableStateOf(true) }
    var anon by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.poll) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question") }, singleLine = true)
                OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Option 1") }, singleLine = true)
                OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Option 2") }, singleLine = true)
                OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("Option 3 (optional)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.multipleAnswers, modifier = Modifier.weight(1f))
                    Switch(checked = multi, onCheckedChange = { multi = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.anonymousPoll, modifier = Modifier.weight(1f))
                    Switch(checked = anon, onCheckedChange = { anon = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val opts = listOf(opt1, opt2, opt3).map { it.trim() }.filter { it.isNotBlank() }
                if (question.isNotBlank() && opts.size >= 2) {
                    onCreate(question.trim(), opts, multi, anon)
                }
            }) { Text(strings.create) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun CreateEventDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onCreate: (title: String, dateStr: String, location: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("الجمعة • 8:00 م") }
    var loc by remember { mutableStateOf("Online Call") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.event) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.displayNameLabel) }, singleLine = true)
                OutlinedTextField(value = dateStr, onValueChange = { dateStr = it }, label = { Text("Date & Time") }, singleLine = true)
                OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text(strings.location) }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onCreate(title.trim(), dateStr.trim(), loc.trim()) }) { Text(strings.create) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun ScheduleMessageDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSchedule: (text: String, delayMinutes: Int) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var delayMin by remember { mutableIntStateOf(60) }
    val chatColors = LocalChatColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.scheduleMessage) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(strings.messageHint) })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10 to "10m", 60 to "1h", 1440 to "24h", 10080 to "7d").forEach { (m, label) ->
                        Surface(
                            color = if (delayMin == m) chatColors.primaryAccent else chatColors.chipUnselectedBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { delayMin = m }
                        ) {
                            Text(label, color = if (delayMin == m) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (text.isNotBlank()) onSchedule(text.trim(), delayMin) }) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun NewChatDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onCreate: (title: String, isGroup: Boolean, description: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var isGroup by remember { mutableStateOf(false) }
    val chatColors = LocalChatColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isGroup) strings.newGroup else strings.newChat) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = if (!isGroup) chatColors.primaryAccent else chatColors.chipUnselectedBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { isGroup = false }
                    ) {
                        Text(strings.newChat, color = if (!isGroup) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                    Surface(
                        color = if (isGroup) chatColors.primaryAccent else chatColors.chipUnselectedBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { isGroup = true }
                    ) {
                        Text(strings.newGroup, color = if (isGroup) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.displayNameLabel) }, singleLine = true)
                if (isGroup) {
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onCreate(title.trim(), isGroup, desc.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = chatColors.primaryAccent)
            ) { Text(strings.create) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun ForwardPickerDialog(
    chats: List<ChatEntity>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onPick: (ChatEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.forward) },
        text = {
            LazyColumn(modifier = Modifier.height(260.dp)) {
                items(chats, key = { it.id }) { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onPick(c) }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(c.title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.close) } }
    )
}

@Composable
fun PinLockDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onUnlockSuccess: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Lock, null) },
        title = { Text(strings.lockedChats) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.enterPin, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) pin = it },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    placeholder = { Text("••••") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (pin.length >= 4) onUnlockSuccess() }) { Text(strings.unlock) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
fun SimpleMessagesListScreen(
    title: String,
    messages: List<MessageEntity>,
    strings: AppStrings,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val chatColors = LocalChatColors.current
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = chatColors.topBarBg, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars).fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back) }
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (messages.isEmpty()) {
                item {
                    Text(strings.emptyChats, color = chatColors.subtitle, modifier = Modifier.padding(top = 40.dp))
                }
            } else {
                items(messages, key = { it.id }) { m ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(m.senderName, style = MaterialTheme.typography.labelMedium, color = chatColors.primaryAccent, fontWeight = FontWeight.Bold)
                                Text(
                                    formatTimeShort(if (m.scheduledAt > 0L) m.scheduledAt else m.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = chatColors.subtitle
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(m.body, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
