package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChannelEntity
import com.example.data.local.StatusEntity
import com.example.i18n.AppStrings
import com.example.ui.components.AvatarBadge
import com.example.ui.components.formatFollowers
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors
import com.example.ui.theme.VerifiedBlue

@Composable
fun UpdatesScreen(
    strings: AppStrings,
    statuses: List<StatusEntity>,
    channels: List<ChannelEntity>,
    onPostStatus: (String, Long, Boolean) -> Unit,
    onLikeStatus: (StatusEntity) -> Unit,
    onViewStatus: (StatusEntity) -> Unit,
    onToggleFollowChannel: (ChannelEntity) -> Unit,
    onToggleMuteChannel: (ChannelEntity) -> Unit,
    onCreateChannel: (String, String) -> Unit,
    onOpenChannel: (ChannelEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val chatColors = LocalChatColors.current
    var viewerStatus by remember { mutableStateOf<StatusEntity?>(null) }
    var showAddStatus by remember { mutableStateOf(false) }
    var showCreateChannel by remember { mutableStateOf(false) }

    val followed = remember(channels) { channels.filter { it.isFollowed } }
    val discover = remember(channels) { channels.filter { !it.isFollowed } }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(chatColors.topBarBg)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.tabUpdates,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Status section header
            item(key = "status_title") {
                Text(
                    text = strings.status,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Horizontal Status Cards (Modern WhatsApp 2026 story cards)
            item(key = "status_cards") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        MyStatusAddCard(strings) { showAddStatus = true }
                    }
                    items(statuses, key = { it.id }) { st ->
                        StatusStoryCard(st, strings) {
                            onViewStatus(st)
                            viewerStatus = st
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = chatColors.divider)
            }

            // Channels Section
            item(key = "channels_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.channels,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { showCreateChannel = true }, modifier = Modifier.testTag("create_channel_btn")) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.createChannel)
                    }
                }
            }

            items(followed, key = { it.id }) { ch ->
                ChannelRow(ch, strings, onOpen = { onOpenChannel(ch) }, onToggleFollow = { onToggleFollowChannel(ch) }, onToggleMute = { onToggleMuteChannel(ch) })
            }

            if (discover.isNotEmpty()) {
                item(key = "discover_title") {
                    Text(
                        text = strings.discoverChannels,
                        style = MaterialTheme.typography.titleSmall,
                        color = chatColors.subtitle,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
                items(discover, key = { "disc_${it.id}" }) { ch ->
                    ChannelRow(ch, strings, onOpen = { onOpenChannel(ch) }, onToggleFollow = { onToggleFollowChannel(ch) }, onToggleMute = { onToggleMuteChannel(ch) })
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddStatus = true },
            containerColor = chatColors.primaryAccent,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp).testTag("add_status_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.myStatus)
        }
    }

    viewerStatus?.let { st ->
        val fresh = statuses.find { it.id == st.id } ?: st
        StoryViewerDialog(
            status = fresh,
            strings = strings,
            onDismiss = { viewerStatus = null },
            onLike = { onLikeStatus(fresh) }
        )
    }

    if (showAddStatus) {
        AddStatusDialog(
            strings = strings,
            onDismiss = { showAddStatus = false },
            onPost = { text, color, isGroup ->
                onPostStatus(text, color, isGroup)
                showAddStatus = false
            }
        )
    }

    if (showCreateChannel) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateChannel = false },
            title = { Text(strings.createChannel) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.displayNameLabel) }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(strings.channels) })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateChannel(name, desc)
                            showCreateChannel = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = chatColors.primaryAccent)
                ) { Text(strings.create) }
            },
            dismissButton = { TextButton(onClick = { showCreateChannel = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
private fun MyStatusAddCard(strings: AppStrings, onClick: () -> Unit) {
    val chatColors = LocalChatColors.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(104.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("my_status_card")
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.padding(top = 6.dp)) {
                AvatarBadge(initials = "أنا", colorIndex = 0, size = 46.dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(chatColors.primaryAccent)
                        .border(2.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
            }
            Text(
                text = strings.myStatus,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StatusStoryCard(status: StatusEntity, strings: AppStrings, onClick: () -> Unit) {
    val chatColors = LocalChatColors.current
    val ringColor = if (status.isViewed) chatColors.subtitle.copy(alpha = 0.5f) else chatColors.primaryAccent
    val drawableRes = when (status.drawableName) {
        "img_status_sunset" -> R.drawable.img_status_sunset
        "img_status_coffee" -> R.drawable.img_status_coffee
        else -> null
    }
    val previewPainter = if (LocalInspectionMode.current && drawableRes != null) painterResource(drawableRes) else null

    Box(
        modifier = Modifier
            .width(104.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(status.bgColorHex))
            .clickable(onClick = onClick)
    ) {
        if (drawableRes != null) {
            AsyncImage(
                model = drawableRes,
                contentDescription = status.userName,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.28f)))
        } else {
            Text(
                text = status.text.take(45),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 8.dp)
            )
        }

        Box(
            modifier = Modifier
                .padding(8.dp)
                .size(34.dp)
                .clip(CircleShape)
                .border(2.dp, ringColor, CircleShape)
                .padding(2.dp)
                .align(Alignment.TopStart)
        ) {
            if (status.isGroupStatus) {
                Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(chatColors.primaryAccent), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Groups, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            } else {
                AvatarBadge(initials = status.userName.take(2), colorIndex = status.userName.hashCode(), size = 30.dp)
            }
        }

        Text(
            text = if (status.isGroupStatus) strings.groupStatusLabel else status.userName,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
        )
    }
}

@Composable
private fun ChannelRow(
    channel: ChannelEntity,
    strings: AppStrings,
    onOpen: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleMute: () -> Unit
) {
    val chatColors = LocalChatColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarBadge(initials = channel.name.take(2), colorIndex = channel.avatarColorIndex, size = 48.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(channel.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (channel.isVerified) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.Verified, null, tint = VerifiedBlue, modifier = Modifier.size(15.dp))
                }
            }
            Text(
                text = if (channel.isFollowed) channel.latestPostText else "${formatFollowers(channel.followersCount)} followers",
                style = MaterialTheme.typography.bodySmall,
                color = chatColors.subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (channel.isFollowed) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(formatTimeShort(channel.latestPostTime), style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                    if (channel.isMuted) Icon(Icons.Rounded.NotificationsOff, null, tint = chatColors.subtitle, modifier = Modifier.size(13.dp))
                    Text("👁 ${formatFollowers(channel.latestPostViews)}", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        if (!channel.isFollowed) {
            Surface(
                color = chatColors.primaryAccent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onToggleFollow)
            ) {
                Text(
                    strings.follow,
                    style = MaterialTheme.typography.labelMedium,
                    color = chatColors.primaryAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        } else {
            IconButton(onClick = onToggleMute) {
                Icon(Icons.Rounded.NotificationsOff, contentDescription = "Mute", tint = if (channel.isMuted) chatColors.subtitle else chatColors.primaryAccent)
            }
        }
    }
}

@Composable
private fun StoryViewerDialog(
    status: StatusEntity,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onLike: () -> Unit
) {
    val drawableRes = when (status.drawableName) {
        "img_status_sunset" -> R.drawable.img_status_sunset
        "img_status_coffee" -> R.drawable.img_status_coffee
        else -> null
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color(status.bgColorHex))) {
            if (drawableRes != null) {
                AsyncImage(
                    model = drawableRes,
                    contentDescription = status.text,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
            }
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Column {
                    LinearProgressIndicator(
                        progress = { 0.7f },
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarBadge(initials = status.userName.take(2), colorIndex = status.userName.hashCode(), size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(status.userName, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(strings.statusExpires24h, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = Color.White)
                        }
                    }
                }
                Text(
                    text = status.text,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Visibility, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${status.viewsCount}", color = Color.White)
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onLike)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (status.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                null,
                                tint = if (status.isLikedByMe) Color(0xFFFF4D6D) else Color.White
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("${status.likesCount}", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddStatusDialog(strings: AppStrings, onDismiss: () -> Unit, onPost: (String, Long, Boolean) -> Unit) {
    var text by remember { mutableStateOf("") }
    var color by remember { mutableLongStateOf(0xFF008069) }
    var isGroup by remember { mutableStateOf(false) }
    var privacy by remember { mutableStateOf("Contacts") }
    var musicTrack by remember { mutableStateOf("") }
    var isVoice by remember { mutableStateOf(false) }
    val palette = listOf(0xFF008069, 0xFF1D4ED8, 0xFF7C3AED, 0xFFDB2777, 0xFFEA580C, 0xFF0F172A)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.myStatus) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(strings.addStatusHint) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(if (color == c) 3.dp else 0.dp, Color.White, CircleShape)
                                .clickable { color = c }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("Contacts", "Except", "Only").forEach { p ->
                        Surface(
                            color = if (privacy == p) Color(0xFF00A884).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { privacy = p }
                        ) { Text(p, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (isVoice) Color(0xFF00A884).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { isVoice = !isVoice }
                    ) { Text(if (isVoice) "🎙 Voice 60s" else "🎙 Voice", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) }
                    Surface(
                        color = if (musicTrack.isNotBlank()) Color(0xFF00A884).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable {
                            musicTrack = if (musicTrack.isBlank()) "🎵 Sunset Lo-Fi (15s)" else ""
                        }
                    ) { Text(musicTrack.ifBlank { "🎵 Add Music" }, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (isGroup) Color(0xFF00A884).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { isGroup = !isGroup }
                    ) {
                        Text(
                            strings.groupStatusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val base = text.trim()
                if (base.isNotBlank() || isVoice) {
                    val composed = buildString {
                        if (isVoice) append("🎙 ")
                        append(base.ifBlank { "Voice Status (60s)" })
                        if (musicTrack.isNotBlank()) append(" • $musicTrack")
                    }
                    onPost(composed, color, isGroup)
                }
            }) { Text(strings.send) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
