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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.prefs.ExtendedPrefs
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageBackupScreen(
    extPrefs: ExtendedPrefs,
    chatsCount: Int,
    isRtl: Boolean,
    onBack: () -> Unit,
    onUpdatePrefs: ((ExtendedPrefs) -> ExtendedPrefs) -> Unit,
    onExportBackup: () -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    fun t(ar: String, en: String) = if (isRtl) ar else en
    var cacheCleared by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("التخزين والنسخ الاحتياطي", "Storage & Backup"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("storage_back_btn")) {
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
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(t("استخدام التخزين", "Storage Usage"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
                            Box(modifier = Modifier.weight(0.45f).height(12.dp).background(colors.primaryAccent))
                            Box(modifier = Modifier.weight(0.25f).height(12.dp).background(Color(0xFF53BDEB)))
                            Box(modifier = Modifier.weight(0.15f).height(12.dp).background(Color(0xFFFFB703)))
                            Box(modifier = Modifier.weight(0.15f).height(12.dp).background(MaterialTheme.colorScheme.surfaceVariant))
                        }
                        Text(
                            t("المحادثات: $chatsCount • وسائط: 24.8 MB • مستندات: 6.4 MB • كاش: ${if (cacheCleared) "0 MB" else "4.2 MB"}",
                              "Chats: $chatsCount • Media: 24.8 MB • Docs: 6.4 MB • Cache: ${if (cacheCleared) "0 MB" else "4.2 MB"}"),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.subtitle
                        )
                        OutlinedButton(
                            onClick = {
                                cacheCleared = true
                                onToast(t("تم تنظيف الملفات المؤقتة بنجاح", "Cache cleared"))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(t("مسح الملفات المؤقتة", "Clear Cache"))
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("النسخ الاحتياطي المشفّر (E2EE)", "End-to-End Encrypted Backup"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Switch(
                                checked = extPrefs.backupEncrypted,
                                onCheckedChange = { on -> onUpdatePrefs { it.copy(backupEncrypted = on) } }
                            )
                        }
                        Text(t("جدولة النسخ التلقائي:", "Auto backup schedule:"), style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("off", "daily", "weekly", "monthly").forEach { s ->
                                FilterChip(
                                    selected = extPrefs.backupSchedule == s,
                                    onClick = { onUpdatePrefs { it.copy(backupSchedule = s) } },
                                    label = { Text(s.replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(t("عبر Wi-Fi فقط", "Wi-Fi only"), modifier = Modifier.weight(1f))
                            Switch(checked = extPrefs.backupWifiOnly, onCheckedChange = { on -> onUpdatePrefs { it.copy(backupWifiOnly = on) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(t("تضمين الفيديوهات", "Include videos"), modifier = Modifier.weight(1f))
                            Switch(checked = extPrefs.backupIncludeVideo, onCheckedChange = { on -> onUpdatePrefs { it.copy(backupIncludeVideo = on) } })
                        }
                        Button(
                            onClick = onExportBackup,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(t("نسخ احتياطي الآن (تصدير JSON)", "Back Up Now (Export JSON)"))
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(t("قواعد التنزيل التلقائي للوسائط", "Auto-Download Media Rules"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(t("التنزيل عبر Wi-Fi", "Download on Wi-Fi"), modifier = Modifier.weight(1f))
                            Switch(checked = extPrefs.autoDownloadWifi, onCheckedChange = { on -> onUpdatePrefs { it.copy(autoDownloadWifi = on) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(t("التنزيل عبر بيانات الهاتف", "Download on Mobile Data"), modifier = Modifier.weight(1f))
                            Switch(checked = extPrefs.autoDownloadMobile, onCheckedChange = { on -> onUpdatePrefs { it.copy(autoDownloadMobile = on) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(t("عرض الوسائط في المعرض", "Media visibility in Gallery"), modifier = Modifier.weight(1f))
                            Switch(checked = extPrefs.mediaVisibility, onCheckedChange = { on -> onUpdatePrefs { it.copy(mediaVisibility = on) } })
                        }
                    }
                }
            }
        }
    }
}
