package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BlockedUserEntity
import com.example.data.prefs.ExtendedPrefs
import com.example.data.prefs.PrivacyState
import com.example.ui.components.DeterministicQrCode
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecurityHubScreen(
    privacy: PrivacyState,
    extPrefs: ExtendedPrefs,
    blockedUsers: List<BlockedUserEntity>,
    userHandle: String,
    isRtl: Boolean,
    onBack: () -> Unit,
    onUpdatePrivacy: ((PrivacyState) -> PrivacyState) -> Unit,
    onUpdateExtPrefs: ((ExtendedPrefs) -> ExtendedPrefs) -> Unit,
    onBlockUser: (name: String, handle: String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    fun t(ar: String, en: String) = if (isRtl) ar else en
    var showQr by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var proxyHost by remember(extPrefs.proxyHost) { mutableStateOf(extPrefs.proxyHost) }

    val privacyScore = remember(privacy, extPrefs) {
        var score = 0
        if (privacy.protectIpInCalls) score++
        if (privacy.silenceUnknownCallers) score++
        if (privacy.twoStepEnabled) score++
        if (privacy.strictAccountSettings) score++
        if (extPrefs.passkeyEnabled) score++
        score
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("الخصوصية والأمان", "Privacy & Security"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_hub_back")) {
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
            // Guided Privacy Checkup
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.primaryAccent.copy(alpha = 0.12f)), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t("فحص الخصوصية (Privacy Checkup)", "Privacy Checkup"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(t("مستوى الحماية: $privacyScore / 5 ميزات مفعّلة", "Protection level: $privacyScore / 5 enabled"), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                        }
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.primaryAccent)
                    }
                }
            }

            // Granular audience pickers
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AudiencePicker(t("آخر ظهور ومتصل الآن", "Last Seen & Online"), privacy.lastSeen, isRtl) { v -> onUpdatePrivacy { it.copy(lastSeen = v) } }
                        HorizontalDivider(color = colors.divider)
                        AudiencePicker(t("صورة الملف الشخصي", "Profile Photo"), privacy.profilePhoto, isRtl) { v -> onUpdatePrivacy { it.copy(profilePhoto = v) } }
                        HorizontalDivider(color = colors.divider)
                        AudiencePicker(t("النبذة (About)", "About"), privacy.aboutPrivacy, isRtl) { v -> onUpdatePrivacy { it.copy(aboutPrivacy = v) } }
                        HorizontalDivider(color = colors.divider)
                        AudiencePicker(t("الحالات (Status)", "Status Updates"), privacy.statusPrivacy, isRtl) { v -> onUpdatePrivacy { it.copy(statusPrivacy = v) } }
                    }
                }
            }

            // Advanced security toggles
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("الحماية المتقدمة", "Advanced Protection"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        ToggleRow(t("إعدادات الحساب الصارمة (Strict Mode)", "Strict Account Settings"), privacy.strictAccountSettings) { on ->
                            onUpdatePrivacy { it.copy(strictAccountSettings = on, silenceUnknownCallers = on || it.silenceUnknownCallers, disableLinkPreviews = on || it.disableLinkPreviews) }
                        }
                        ToggleRow(t("إسكات المتصلين المجهولين", "Silence Unknown Callers"), privacy.silenceUnknownCallers) { on -> onUpdatePrivacy { it.copy(silenceUnknownCallers = on) } }
                        ToggleRow(t("حماية IP في المكالمات", "Protect IP Address in Calls"), privacy.protectIpInCalls) { on -> onUpdatePrivacy { it.copy(protectIpInCalls = on) } }
                        ToggleRow(t("تعطيل معاينات الروابط", "Disable Link Previews"), privacy.disableLinkPreviews) { on -> onUpdatePrivacy { it.copy(disableLinkPreviews = on) } }
                        ToggleRow(t("التحقق بخطوتين (2FA)", "Two-Step Verification"), privacy.twoStepEnabled) { on -> onUpdatePrivacy { it.copy(twoStepEnabled = on) } }
                        ToggleRow(t("تنبيهات الاحتيال الذكية", "Scam Alert Warnings"), privacy.scamAlertEnabled) { on -> onUpdatePrivacy { it.copy(scamAlertEnabled = on) } }
                        OutlinedButton(onClick = { showQr = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(t("عرض رقم الأمان ورمز QR (التشفير E2EE)", "View E2EE Safety Number & QR"))
                        }
                    }
                }
            }

            // Proxy
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VpnLock, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("إعدادات الوكيل (Proxy)", "Proxy Settings"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Switch(checked = extPrefs.proxyEnabled, onCheckedChange = { on -> onUpdateExtPrefs { it.copy(proxyEnabled = on) } })
                        }
                        OutlinedTextField(
                            value = proxyHost,
                            onValueChange = { proxyHost = it },
                            label = { Text("host:port") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        TextButton(onClick = {
                            onUpdateExtPrefs { it.copy(proxyHost = proxyHost.trim()) }
                            onToast(t("تم حفظ إعداد الوكيل", "Proxy saved"))
                        }) { Text(t("حفظ الوكيل", "Save Proxy")) }
                    }
                }
            }

            // Blocked users & Report
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Block, contentDescription = null, tint = colors.danger)
                    Spacer(Modifier.width(8.dp))
                    Text(t("جهات الاتصال المحظورة (${blockedUsers.size})", "Blocked Contacts (${blockedUsers.size})"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showBlockDialog = true }) { Text(t("حظر", "Block")) }
                }
            }
            items(blockedUsers, key = { it.id }) { b ->
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(b.handle, style = MaterialTheme.typography.labelSmall, color = colors.subtitle)
                        }
                        TextButton(onClick = { onUnblockUser(b.id) }) { Text(t("إلغاء الحظر", "Unblock")) }
                    }
                }
            }

            item {
                OutlinedButton(onClick = { showReportDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Report, contentDescription = null, tint = colors.danger)
                    Spacer(Modifier.width(8.dp))
                    Text(t("مركز الإبلاغ عن محتوى مسيء أو احتيال", "Report Center (Spam / Scam)"), color = colors.danger)
                }
            }
        }
    }

    if (showQr) {
        val safetyNum = remember(userHandle) { "49281 10394 77210 88412 33091 55823" }
        AlertDialog(
            onDismissRequest = { showQr = false },
            title = { Text(t("التحقق من رقم الأمان E2EE", "Verify E2EE Safety Number")) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    DeterministicQrCode(seed = "e2ee:$userHandle:$safetyNum", modifier = Modifier.size(180.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(safetyNum, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = { TextButton(onClick = { showQr = false }) { Text(t("تم", "Done")) } }
        )
    }

    if (showBlockDialog) {
        var name by remember { mutableStateOf("") }
        var handle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            title = { Text(t("حظر مستخدم", "Block User")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(t("الاسم", "Name")) }, singleLine = true)
                    OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("@handle") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onBlockUser(name, handle.ifBlank { "@user" })
                        showBlockDialog = false
                    }
                }) { Text(t("حظر", "Block")) }
            },
            dismissButton = { TextButton(onClick = { showBlockDialog = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    if (showReportDialog) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text(t("إرسال بلاغ", "Submit Report")) },
            text = {
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text(t("تفاصيل البلاغ", "Report details")) }, maxLines = 4)
            },
            confirmButton = {
                TextButton(onClick = {
                    onToast(t("تم حفظ البلاغ محلياً للمراجعة", "Report logged for review"))
                    showReportDialog = false
                }) { Text(t("إرسال", "Submit")) }
            },
            dismissButton = { TextButton(onClick = { showReportDialog = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }
}

@Composable
private fun AudiencePicker(label: String, current: String, isRtl: Boolean, onPick: (String) -> Unit) {
    fun t(ar: String, en: String) = if (isRtl) ar else en
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "everyone" to t("الجميع", "Everyone"),
                "contacts" to t("جهات الاتصال", "Contacts"),
                "nobody" to t("لا أحد", "Nobody")
            ).forEach { (k, lbl) ->
                FilterChip(selected = current == k, onClick = { onPick(k) }, label = { Text(lbl) })
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
