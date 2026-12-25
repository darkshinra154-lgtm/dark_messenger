package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.CallEntity
import com.example.i18n.AppStrings
import com.example.ui.ActiveCallUi
import com.example.ui.components.AvatarBadge
import com.example.ui.components.formatDuration
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors
import kotlinx.coroutines.delay

@Composable
fun CallsScreen(
    strings: AppStrings,
    calls: List<CallEntity>,
    onStartCall: (name: String, initials: String, colorIdx: Int, isVideo: Boolean, isGroup: Boolean, linkCode: String) -> Unit,
    onCopyLink: (String) -> Unit,
    isRtl: Boolean = true,
    onQuickReplyMissed: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val chatColors = LocalChatColors.current
    var showMissedOnly by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var showDialPad by remember { mutableStateOf(false) }

    val favorites = remember(calls) { calls.filter { it.isFavorite } }
    val filtered = remember(calls, showMissedOnly) {
        if (showMissedOnly) calls.filter { it.direction == "missed" } else calls
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth().background(chatColors.topBarBg).padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.tabCalls,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showDialPad = true }, modifier = Modifier.testTag("open_dial_pad_btn")) {
                        Icon(Icons.Rounded.Call, contentDescription = if (isRtl) "لوحة الاتصال" else "Dial Pad", tint = chatColors.primaryAccent)
                    }
                }
            }

            if (favorites.isNotEmpty()) {
                item(key = "fav_title") {
                    Text(strings.callsFavorites, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
                item(key = "fav_row") {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(favorites, key = { "fav_${it.id}" }) { call ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    onStartCall(call.contactName, call.contactInitials, call.avatarColorIndex, call.isVideo, call.isGroup, "")
                                }
                            ) {
                                AvatarBadge(initials = call.contactInitials, colorIndex = call.avatarColorIndex, size = 50.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(call.contactName.split(" ").first(), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            // Create Call Link Card (Waiting room & Guests)
            item(key = "call_link") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLinkDialog = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("create_call_link_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(chatColors.primaryAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Link, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(strings.createCallLink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(strings.createCallLinkSub, style = MaterialTheme.typography.bodySmall, color = chatColors.subtitle)
                    }
                }
            }

            // Filter Pills
            item(key = "calls_filter") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(strings.recentCalls, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Surface(
                        color = if (!showMissedOnly) chatColors.chipSelectedBg else chatColors.chipUnselectedBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { showMissedOnly = false }
                    ) {
                        Text(strings.allCalls, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                    Surface(
                        color = if (showMissedOnly) chatColors.danger.copy(alpha = 0.16f) else chatColors.chipUnselectedBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { showMissedOnly = true }
                    ) {
                        Text(strings.missedCalls, style = MaterialTheme.typography.labelSmall, color = if (showMissedOnly) chatColors.danger else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }

            items(filtered, key = { it.id }) { call ->
                val isMissed = call.direction == "missed"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartCall(call.contactName, call.contactInitials, call.avatarColorIndex, call.isVideo, call.isGroup, "") }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarBadge(initials = call.contactInitials, colorIndex = call.avatarColorIndex, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            call.contactName,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isMissed) chatColors.danger else MaterialTheme.colorScheme.onBackground
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (call.direction == "outgoing") Icons.AutoMirrored.Rounded.CallMade else Icons.AutoMirrored.Rounded.CallReceived,
                                contentDescription = null,
                                tint = if (isMissed) chatColors.danger else chatColors.primaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                buildString {
                                    append(formatTimeShort(call.timestamp))
                                    if (call.durationSec > 0) append(" • ${formatDuration(call.durationSec)}")
                                    if (call.isGroup) append(" • ${call.participantsCount}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = chatColors.subtitle
                            )
                        }
                    }
                    IconButton(onClick = { onStartCall(call.contactName, call.contactInitials, call.avatarColorIndex, call.isVideo, call.isGroup, "") }) {
                        Icon(if (call.isVideo) Icons.Rounded.Videocam else Icons.Rounded.Call, contentDescription = "Call", tint = chatColors.primaryAccent)
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showLinkDialog = true },
            containerColor = chatColors.primaryAccent,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp)
        ) {
            Icon(Icons.Rounded.Call, contentDescription = strings.createCallLink)
        }
    }

    if (showLinkDialog) {
        var waitingRoom by remember { mutableStateOf(true) }
        val linkCode = remember { "https://digitalchat.local/call/dc-${(1000..9999).random()}" }
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text(strings.createCallLink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(linkCode, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.waitingRoom, modifier = Modifier.weight(1f))
                        Switch(checked = waitingRoom, onCheckedChange = { waitingRoom = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onCopyLink(linkCode)
                    onStartCall("Guest Call Room", "GC", 0, true, true, linkCode)
                    showLinkDialog = false
                }) { Text(strings.callVideo) }
            },
            dismissButton = { TextButton(onClick = { showLinkDialog = false }) { Text(strings.close) } }
        )
    }

    if (showDialPad) {
        DialPadDialog(
            isRtl = isRtl,
            onDismiss = { showDialPad = false },
            onDial = { number, isVideo ->
                onStartCall(number, number.takeLast(2), 1, isVideo, false, "")
            }
        )
    }
}

@Composable
fun ActiveCallOverlay(
    call: ActiveCallUi,
    strings: AppStrings,
    onUpdate: ((ActiveCallUi) -> ActiveCallUi) -> Unit,
    onEnd: () -> Unit
) {
    var elapsedSec by remember(call.startedAt) { mutableIntStateOf(0) }
    LaunchedEffect(call.startedAt) {
        while (true) {
            delay(1000L)
            elapsedSec++
        }
    }
    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF0A2A22), Color(0xFF0B141A), Color(0xFF091116))))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 24.dp)) {
                    Text(
                        text = if (call.isVideo) strings.callVideo else strings.tabCalls,
                        color = Color(0xFF8696A0),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(call.contactName, color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(formatDuration(elapsedSec), color = Color(0xFF00A884), style = MaterialTheme.typography.titleMedium)
                    if (call.callLinkCode.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(color = Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(50)) {
                            Text("${strings.waitingRoom}: ${call.waitingRoomCount}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                        }
                    }
                }

                AvatarBadge(initials = call.initials, colorIndex = call.avatarColorIndex, size = 126.dp, isOnline = true)

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CallPillToggle(Icons.Rounded.GraphicEq, strings.callNoiseCancel, call.isNoiseCancel) {
                            onUpdate { it.copy(isNoiseCancel = !it.isNoiseCancel) }
                        }
                        CallPillToggle(Icons.Rounded.PanTool, strings.callRaiseHand, call.isHandRaised) {
                            onUpdate { it.copy(isHandRaised = !it.isHandRaised) }
                        }
                        CallPillToggle(Icons.Rounded.SwapHoriz, strings.callTransfer, false) {}
                    }
                    Spacer(Modifier.height(22.dp))
                    Surface(color = Color(0xFF1F2C34), shape = RoundedCornerShape(32.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CallCircleBtn(if (call.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic, call.isMuted) {
                                onUpdate { it.copy(isMuted = !it.isMuted) }
                            }
                            CallCircleBtn(Icons.Rounded.VolumeUp, call.isSpeaker) {
                                onUpdate { it.copy(isSpeaker = !it.isSpeaker) }
                            }
                            CallCircleBtn(if (call.isVideoOff) Icons.Rounded.VideocamOff else Icons.Rounded.Videocam, !call.isVideoOff) {
                                onUpdate { it.copy(isVideoOff = !it.isVideoOff) }
                            }
                            CallCircleBtn(Icons.Rounded.Cameraswitch, false) {}
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEA4335))
                                    .clickable(onClick = onEnd)
                                    .testTag("end_call_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CallEnd, contentDescription = strings.callEnd, tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallCircleBtn(icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) Color.White else Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (active) Color(0xFF111B21) else Color.White)
    }
}

@Composable
private fun CallPillToggle(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (active) Color(0xFF00A884) else Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
    }
}
