package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prefs.ExtendedPrefs
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlusHubScreen(
    extPrefs: ExtendedPrefs,
    isRtl: Boolean,
    onBack: () -> Unit,
    onUpdatePrefs: ((ExtendedPrefs) -> ExtendedPrefs) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    fun t(ar: String, en: String) = if (isRtl) ar else en

    val icons = listOf("Emerald Classic", "Midnight Obsidian", "Ocean Sapphire", "Royal Gold")
    val reactionSets = listOf(
        "❤️,👍,🔥,😂,😮,🙏",
        "💚,⭐,🚀,🎉,🤝,💡",
        "👏,😍,🤣,💯,✨,🙌"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("ديجيتال شات بلس", "Digital Chat Plus"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("plus_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = t("رجوع", "Back"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.topBarBg)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(color = colors.primaryAccent.copy(alpha = 0.14f), shape = RoundedCornerShape(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t("تفعيل مزايا Plus (معاينة محلية)", "Enable Plus Features (Local)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                t("20 محادثة مثبتة، جدولة التركيز، أيقونات فاخرة، وتفاعلات مخصصة.", "20 pinned chats, focus schedules, premium icons & custom reactions."),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.subtitle
                            )
                        }
                        Switch(
                            checked = extPrefs.plusActive,
                            onCheckedChange = { on -> onUpdatePrefs { it.copy(plusActive = on) } },
                            modifier = Modifier.testTag("plus_active_switch")
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = colors.primaryAccent)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t("الحد الأقصى للمحادثات المثبتة", "Max Pinned Chats"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                if (extPrefs.plusActive) t("20 محادثة مفعلة عبر Plus", "20 chats unlocked with Plus") else t("3 محادثات (عادي)", "3 chats (Standard)"),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.subtitle
                            )
                        }
                        Text(if (extPrefs.plusActive) "20" else "3", style = MaterialTheme.typography.headlineSmall, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = colors.primaryAccent)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t("جدولة وضع التركيز", "Focus Mode Schedule"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(t("كتم الإشعارات تلقائياً: ${extPrefs.plusFocusWindow}", "Auto-mute window: ${extPrefs.plusFocusWindow}"), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                        }
                        Switch(
                            checked = extPrefs.plusFocusSchedule,
                            onCheckedChange = { on -> onUpdatePrefs { it.copy(plusFocusSchedule = on) } }
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Style, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("نمط أيقونة التطبيق والثيم", "App Icon & Theme Style"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            icons.forEach { ic ->
                                FilterChip(
                                    selected = extPrefs.plusAppIconStyle == ic,
                                    onClick = { onUpdatePrefs { it.copy(plusAppIconStyle = ic) } },
                                    label = { Text(ic) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(t("شريط التفاعلات السريعة المفضل (6 رموز)", "Favorite Quick Reactions (6 Emojis)"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        reactionSets.forEach { set ->
                            Surface(
                                color = if (extPrefs.plusFavoriteReactions == set) colors.chipSelectedBg else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                onClick = { onUpdatePrefs { it.copy(plusFavoriteReactions = set) } },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(set.replace(",", "  "), fontSize = 22.sp, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
