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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.prefs.AppPrefs
import com.example.data.prefs.PrivacyState
import com.example.data.sync.SyncUiState
import com.example.i18n.AppStrings
import com.example.i18n.SupportedLanguages
import com.example.ui.components.AvatarBadge
import com.example.ui.components.DeterministicQrCode
import com.example.ui.components.SyncStatusChip
import com.example.ui.theme.LocalChatColors

@Composable
fun SettingsScreen(
    strings: AppStrings,
    prefs: AppPrefs,
    syncState: SyncUiState,
    onSaveServerUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetWallpaper: (Int) -> Unit,
    onSetBubbleTheme: (Int) -> Unit,
    onUpdatePrivacy: ((PrivacyState) -> PrivacyState) -> Unit,
    onExportBackup: () -> Unit,
    onOpenStarred: () -> Unit,
    onOpenScheduled: () -> Unit,
    onSignOut: () -> Unit,
    onOpenProfileAccount: () -> Unit = {},
    onOpenPrivacyHub: () -> Unit = {},
    onOpenStorageBackup: () -> Unit = {},
    onOpenNotifHelp: () -> Unit = {},
    onOpenLinkedDevices: () -> Unit = {},
    onOpenCommunities: () -> Unit = {},
    onOpenBroadcasts: () -> Unit = {},
    onOpenBusinessHub: () -> Unit = {},
    onOpenPlusHub: () -> Unit = {},
    onOpenParental: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    isRtl: Boolean = true,
    modifier: Modifier = Modifier
) {
    val chatColors = LocalChatColors.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showDevicesDialog by remember { mutableStateOf(false) }

    val currentLangLabel = remember(prefs.languageCode) {
        SupportedLanguages.all.find { it.code == prefs.languageCode }?.nativeName ?: prefs.languageCode
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item(key = "header") {
            Text(
                text = strings.settings,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.fillMaxWidth().background(chatColors.topBarBg).padding(horizontal = 16.dp, vertical = 14.dp)
            )
        }

        // Profile Card
        item(key = "profile") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarBadge(initials = prefs.user.displayName.take(2), colorIndex = 0, size = 62.dp, isOnline = true)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(prefs.user.displayName, style = MaterialTheme.typography.titleLarge)
                    Text("@${prefs.user.username} • ${prefs.user.email}", style = MaterialTheme.typography.bodySmall, color = chatColors.subtitle)
                    if (prefs.user.phone.isNotBlank()) {
                        Text(prefs.user.phone, style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                    } else {
                        Text("${strings.phoneOptionalLabel} — OK", style = MaterialTheme.typography.labelSmall, color = chatColors.primaryAccent)
                    }
                    Text(prefs.user.about, style = MaterialTheme.typography.bodySmall, color = chatColors.subtitle)
                }
                IconButton(onClick = { showQrDialog = true }, modifier = Modifier.testTag("profile_qr_btn")) {
                    Icon(Icons.Rounded.QrCode2, contentDescription = "QR", tint = chatColors.primaryAccent, modifier = Modifier.size(28.dp))
                }
            }
            HorizontalDivider(color = chatColors.divider)
        }

        // Live Server & Offline-First Sync Dashboard Card
        item(key = "sync_card") {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Dns, null, tint = chatColors.primaryAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.serverSettings, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = onSyncNow, modifier = Modifier.testTag("settings_sync_now_btn")) {
                            Icon(Icons.Rounded.Sync, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.syncNow)
                        }
                    }
                    SyncStatusChip(syncState.connectionState, syncState.pendingCount, strings, onClick = { showServerDialog = true })
                    Spacer(Modifier.height(6.dp))
                    Text("${strings.serverUrlLabel}: ${syncState.serverUrl}", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                    Text("${strings.pendingQueue}: ${syncState.pendingCount} • seq #${syncState.lastSeq}", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                    TextButton(onClick = { showServerDialog = true }, modifier = Modifier.align(Alignment.End)) {
                        Text(strings.edit)
                    }
                }
            }
        }

        item(key = "items") {
            val t: (String, String) -> String = { ar, en -> if (isRtl) ar else en }
            SettingsRow(Icons.Rounded.Security, t("الملف الشخصي والحساب", "Profile & Account"), t("المعرف، مفتاح المرور، حسابان، سجل الأمان", "Handle, Passkey, Dual Accounts, Alerts"), testTag = "settings_profile_row") { onOpenProfileAccount() }
            SettingsRow(Icons.Rounded.Language, strings.language, currentLangLabel, testTag = "settings_language_row") { showLanguageDialog = true }
            SettingsRow(Icons.Rounded.Palette, strings.appearance, "${prefs.themeMode.uppercase()} • ${(prefs.fontScale * 100).toInt()}%") { showAppearanceDialog = true }
            SettingsRow(Icons.Rounded.Lock, strings.privacy, t("فحص الخصوصية، الوضع الصارم، الوكيل، الحظر", "Checkup, Strict Mode, Proxy, Blocked"), testTag = "settings_privacy_hub_row") { onOpenPrivacyHub() }
            SettingsRow(Icons.Rounded.Download, t("التخزين والنسخ الاحتياطي", "Storage & Backup"), t("نسخ مشفّر E2EE، جدولة، تنزيل تلقائي", "E2EE Backup, Schedule, Auto-Download"), testTag = "settings_storage_row") { onOpenStorageBackup() }
            SettingsRow(Icons.Rounded.Dns, t("الإشعارات وإمكانية الوصول والمساعدة", "Notifications, Access & Help"), t("هجري، أرقام عربية، قوالب، الأسئلة الشائعة", "Hijri, Numerals, Templates, FAQ"), testTag = "settings_notif_help_row") { onOpenNotifHelp() }
            SettingsRow(Icons.Rounded.Devices, strings.linkedDevices, t("ربط حتى 4 أجهزة عبر QR", "Web / Desktop (max 4)"), testTag = "settings_devices_row") { onOpenLinkedDevices() }
            HorizontalDivider(color = chatColors.divider, modifier = Modifier.padding(vertical = 6.dp))
            SettingsRow(Icons.Rounded.Star, t("المجتمعات", "Communities"), t("حتى 100 مجموعة فرعية و 2000 عضو", "Up to 100 sub-groups & 2,000 members")) { onOpenCommunities() }
            SettingsRow(Icons.Rounded.Sync, t("قوائم الرسائل الجماعية", "Broadcast Lists"), t("إرسال فردي حتى 256 مستلم", "Send individually up to 256")) { onOpenBroadcasts() }
            SettingsRow(Icons.Rounded.Security, t("مساعد Gemini الذكي", "Gemini AI Assistant"), t("عبر خادم Node.js الآمن", "Via secure Node.js proxy"), testTag = "settings_ai_row") { onOpenAiAssistant() }
            SettingsRow(Icons.Rounded.Palette, t("مركز الأعمال (Business)", "Business Hub"), t("كتالوج، سلة، ردود سريعة، تحليلات", "Catalog, Cart, Quick Replies, Analytics")) { onOpenBusinessHub() }
            SettingsRow(Icons.Rounded.Star, t("ديجيتال شات بلس (Plus)", "Digital Chat Plus"), t("20 مثبتة، جدولة التركيز، أيقونات", "20 pinned, Focus, Custom Icons")) { onOpenPlusHub() }
            SettingsRow(Icons.Rounded.Lock, t("رقابة الوالدين", "Parental Controls"), t("رمز PIN، ربط المراهقين، حد الذكاء", "PIN Lock, Teen Link, AI Limits")) { onOpenParental() }
            HorizontalDivider(color = chatColors.divider, modifier = Modifier.padding(vertical = 6.dp))
            SettingsRow(Icons.Rounded.Star, strings.starredMessages, "") { onOpenStarred() }
            SettingsRow(Icons.Rounded.Schedule, strings.scheduledMessages, "10 min – 14 days") { onOpenScheduled() }
            SettingsRow(Icons.Rounded.Download, strings.exportBackupJson, strings.jsonDbBadge) { onExportBackup() }
            HorizontalDivider(color = chatColors.divider, modifier = Modifier.padding(vertical = 6.dp))
            SettingsRow(Icons.AutoMirrored.Rounded.Logout, strings.signOut, prefs.user.provider, tint = chatColors.danger, testTag = "settings_signout_row") { onSignOut() }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(strings.language) },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(SupportedLanguages.all, key = { it.code }) { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetLanguage(lang.code)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = prefs.languageCode == lang.code, onClick = {
                                onSetLanguage(lang.code)
                                showLanguageDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(lang.nativeName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(lang.englishName, style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text(strings.close) } }
        )
    }

    if (showServerDialog) {
        var urlDraft by remember(prefs.serverUrl) { mutableStateOf(prefs.serverUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text(strings.serverSettings) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = urlDraft,
                        onValueChange = { urlDraft = it },
                        label = { Text(strings.serverUrlLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Emulator: http://10.0.2.2:3000", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                    Text("Phone Wi-Fi: http://<LAN-IP>:3000", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                }
            },
            confirmButton = {
                Button(onClick = { onSaveServerUrl(urlDraft); showServerDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = chatColors.primaryAccent)) {
                    Text(strings.save)
                }
            },
            dismissButton = { TextButton(onClick = { showServerDialog = false }) { Text(strings.cancel) } }
        )
    }

    if (showPrivacyDialog) {
        val p = prefs.privacy
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(strings.privacy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PrivacySwitch("Read Receipts", p.readReceipts) { v -> onUpdatePrivacy { it.copy(readReceipts = v) } }
                    PrivacySwitch("Silence Unknown Callers", p.silenceUnknownCallers) { v -> onUpdatePrivacy { it.copy(silenceUnknownCallers = v) } }
                    PrivacySwitch("Protect IP in Calls", p.protectIpInCalls) { v -> onUpdatePrivacy { it.copy(protectIpInCalls = v) } }
                    PrivacySwitch("Scam Alert (On-Device)", p.scamAlertEnabled) { v -> onUpdatePrivacy { it.copy(scamAlertEnabled = v) } }
                    PrivacySwitch("Strict Account Settings", p.strictAccountSettings) { v -> onUpdatePrivacy { it.copy(strictAccountSettings = v) } }
                    PrivacySwitch("App Lock (PIN)", p.appLockEnabled) { v -> onUpdatePrivacy { it.copy(appLockEnabled = v) } }
                }
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text(strings.close) } }
        )
    }

    if (showAppearanceDialog) {
        AlertDialog(
            onDismissRequest = { showAppearanceDialog = false },
            title = { Text(strings.appearance) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("system" to strings.themeSystem, "light" to strings.themeLight, "dark" to strings.themeDark).forEach { (k, lbl) ->
                            Surface(
                                color = if (prefs.themeMode == k) chatColors.primaryAccent else chatColors.chipUnselectedBg,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onSetThemeMode(k) }
                            ) {
                                Text(lbl, color = if (prefs.themeMode == k) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                    Text("Bubble Theme", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(0xFF00A884L, 0xFF2563EBL, 0xFF7C3AEDL, 0xFF0F766EL).forEachIndexed { idx, hex ->
                            Box(
                                modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(hex)).clickable { onSetBubbleTheme(idx) }
                            )
                        }
                    }
                    Text("Wallpaper Preset", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(0xFFEFEAE2L, 0xFFE6EEF8L, 0xFFF3ECF8L, 0xFFEAF4ECL).forEachIndexed { idx, hex ->
                            Box(
                                modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(hex)).clickable { onSetWallpaper(idx) }
                            )
                        }
                    }
                    Text("Font Scale: ${(prefs.fontScale * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(value = prefs.fontScale, onValueChange = onSetFontScale, valueRange = 0.85f..1.25f)
                }
            },
            confirmButton = { TextButton(onClick = { showAppearanceDialog = false }) { Text(strings.close) } }
        )
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("@${prefs.user.username}") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    DeterministicQrCode("digitalchat:${prefs.user.username}", modifier = Modifier.size(200.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("https://digitalchat.local/@${prefs.user.username}", style = MaterialTheme.typography.labelSmall, color = chatColors.subtitle)
                }
            },
            confirmButton = { TextButton(onClick = { showQrDialog = false }) { Text(strings.close) } }
        )
    }

    if (showDevicesDialog) {
        AlertDialog(
            onDismissRequest = { showDevicesDialog = false },
            title = { Text(strings.linkedDevices) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    DeterministicQrCode("link:${syncState.serverUrl}:${prefs.user.id}", modifier = Modifier.size(160.dp))
                    Text("Scan from Digital Chat Web / Desktop to link (max 4 devices).", style = MaterialTheme.typography.bodySmall, color = chatColors.subtitle)
                }
            },
            confirmButton = { TextButton(onClick = { showDevicesDialog = false }) { Text(strings.close) } }
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    testTag: String = "",
    onClick: () -> Unit
) {
    val chatColors = LocalChatColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = if (tint == chatColors.danger) tint else chatColors.subtitle, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = tint)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = chatColors.subtitle)
            }
        }
    }
}

@Composable
private fun PrivacySwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
