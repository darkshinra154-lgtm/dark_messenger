package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChannelEntity
import com.example.data.local.ChannelPostEntity
import com.example.i18n.AppStrings
import com.example.ui.components.AvatarBadge
import com.example.ui.components.formatFollowers
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors
import com.example.ui.theme.VerifiedBlue

@Composable
fun ChannelDetailScreen(
    channel: ChannelEntity,
    posts: List<ChannelPostEntity>,
    strings: AppStrings,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onAddPost: (String) -> Unit,
    onReactPost: (ChannelPostEntity, String) -> Unit
) {
    BackHandler(onBack = onBack)
    val chatColors = LocalChatColors.current
    var draftPost by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(chatColors.wallpaperBg)
            .imePadding()
    ) {
        Surface(color = chatColors.topBarBg, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars).fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back) }
                AvatarBadge(channel.name.take(2), channel.avatarColorIndex, size = 38.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(channel.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (channel.isVerified) {
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.Verified, null, tint = VerifiedBlue, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text("${formatFollowers(channel.followersCount)} followers", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                }
                TextButton(onClick = onToggleFollow) {
                    Text(if (channel.isFollowed) strings.following else strings.follow, color = chatColors.primaryAccent)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(posts, key = { it.id }) { post ->
                Surface(color = chatColors.incomingBubble, shape = RoundedCornerShape(18.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (post.drawableName == "img_channel_tech") {
                            val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_channel_tech) else null
                            AsyncImage(
                                model = R.drawable.img_channel_tech,
                                contentDescription = channel.name,
                                placeholder = preview,
                                error = preview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        Text(post.body, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("🔥", "❤️", "👍").forEach { e ->
                                    val selected = post.myReaction == e
                                    Surface(
                                        color = if (selected) chatColors.primaryAccent.copy(alpha = 0.2f) else chatColors.chipUnselectedBg,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .border(if (selected) 1.dp else 0.dp, if (selected) chatColors.primaryAccent else Color.Transparent, RoundedCornerShape(50))
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onReactPost(post, e) }
                                    ) {
                                        Text(e, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                            }
                            Text("👁 ${formatFollowers(post.viewsCount)} • ${formatTimeShort(post.createdAt)}", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                        }
                    }
                }
            }
        }

        if (channel.isOwnedByMe) {
            Surface(color = chatColors.topBarBg, modifier = Modifier.navigationBarsPadding().fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = draftPost,
                        onValueChange = { draftPost = it },
                        placeholder = { Text(strings.messageHint) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    IconButton(onClick = {
                        if (draftPost.isNotBlank()) {
                            onAddPost(draftPost)
                            draftPost = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.send, tint = chatColors.primaryAccent)
                    }
                }
            }
        }
    }
}
