package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StickerEntity
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StickersAndGifSheet(
    stickers: List<StickerEntity>,
    isRtl: Boolean,
    onDismiss: () -> Unit,
    onPickSticker: (StickerEntity) -> Unit,
    onPickGif: (String) -> Unit,
    onToggleFavorite: (StickerEntity) -> Unit,
    onCreateSticker: (label: String, emoji: String, pack: String, effect: Boolean) -> Unit
) {
    val colors = LocalChatColors.current
    var tab by remember { mutableStateOf("All") }
    var showCreate by remember { mutableStateOf(false) }

    fun t(ar: String, en: String) = if (isRtl) ar else en
    val tabs = listOf(
        "All" to t("الكل", "All"),
        "Fav" to t("المفضلة", "Favorites"),
        "Effects" to t("مؤثرات Plus", "Plus Effects"),
        "Avatar" to t("أفاتار", "Avatar"),
        "GIF" to "GIF"
    )
    val gifs = listOf(
        "🎉 Celebrate!", "😂 Laughing", "👏 Bravo!", "🔥 Awesome!",
        "❤️ Love it", "🤔 Hmm...", "☕ Coffee Time", "🚀 Let's Go!"
    )

    val filtered = remember(stickers, tab) {
        when (tab) {
            "Fav" -> stickers.filter { it.isFavorite }
            "Effects" -> stickers.filter { it.hasEffect }
            "Avatar" -> stickers.filter { it.packName.contains("Avatar", true) || it.packName.contains("أفاتار") }
            else -> stickers
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(t("الملصقات و GIF", "Stickers & GIF"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { showCreate = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(t("إنشاء ملصق", "Create"))
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(tabs) { (k, label) ->
                    FilterChip(selected = tab == k, onClick = { tab = k }, label = { Text(label) })
                }
            }

            if (tab == "GIF") {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(gifs) { gif ->
                        Surface(
                            color = colors.chipSelectedBg,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.clickable {
                                onPickGif(gif)
                                onDismiss()
                            }
                        ) {
                            Text(
                                "[GIF] $gif",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryAccent,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { s ->
                        Surface(
                            color = if (s.hasEffect) colors.primaryAccent.copy(alpha = 0.14f) else colors.cardElevated,
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier.clickable {
                                onPickSticker(s)
                                onDismiss()
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = { onToggleFavorite(s) }) {
                                        Icon(
                                            if (s.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = t("تفضيل", "Favorite"),
                                            tint = if (s.isFavorite) colors.danger else colors.subtitle,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(s.emoji, fontSize = 32.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(s.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var label by remember { mutableStateOf("") }
        var emoji by remember { mutableStateOf("🌟") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(t("إنشاء ملصق مخصص", "Create Custom Sticker")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = emoji, onValueChange = { emoji = it }, label = { Text(t("إيموجي", "Emoji")) }, singleLine = true)
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text(t("الوصف", "Label")) }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (label.isNotBlank() && emoji.isNotBlank()) {
                        onCreateSticker(label, emoji, t("مخصص", "Custom"), false)
                        showCreate = false
                    }
                }) { Text(t("حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }
}
