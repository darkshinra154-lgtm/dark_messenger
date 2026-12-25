package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.sp
import com.example.data.local.SecurityAlertEntity
import com.example.data.prefs.ExtendedPrefs
import com.example.data.prefs.UserProfile
import com.example.ui.components.DeterministicQrCode
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAndAccountScreen(
    user: UserProfile,
    extPrefs: ExtendedPrefs,
    securityAlerts: List<SecurityAlertEntity>,
    isRtl: Boolean,
    onBack: () -> Unit,
    onSaveProfile: (name: String, about: String, phone: String, username: String) -> Unit,
    onUpdateExtPrefs: ((ExtendedPrefs) -> ExtendedPrefs) -> Unit,
    onCopyText: (String) -> Unit,
    onDeleteAccount: () -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    fun t(ar: String, en: String) = if (isRtl) ar else en

    var name by remember(user.displayName) { mutableStateOf(user.displayName) }
    var about by remember(user.about) { mutableStateOf(user.about) }
    var username by remember(user.username) { mutableStateOf(user.username) }
    var phone by remember(user.phone) { mutableStateOf(user.phone) }
    var usernameKey by remember(extPrefs.usernameKey) { mutableStateOf(extPrefs.usernameKey) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showTransferQr by remember { mutableStateOf(false) }
    var pickedPhotoHint by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pickedPhotoHint = uri.lastPathSegment ?: "selected_photo"
            onToast(t("تم اختيار صورة الملف الشخصي بنجاح", "Profile photo selected"))
        }
    }

    val avatarEmojis = listOf("😊", "😎", "🚀", "🌟", "🎧", "🧠")
    val currentAvatarEmoji = extPrefs.avatarStyle.substringBefore("|", "😊")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("الملف الشخصي والحساب", "Profile & Account"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_btn")) {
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
            // Profile editor
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(currentAvatarEmoji, fontSize = 40.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(user.email, style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                            }
                            OutlinedButton(onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) {
                                Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t("صورة", "Photo"))
                            }
                        }
                        if (pickedPhotoHint.isNotBlank()) {
                            Text("Selected: $pickedPhotoHint", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            avatarEmojis.forEach { e ->
                                FilterChip(
                                    selected = currentAvatarEmoji == e,
                                    onClick = { onUpdateExtPrefs { it.copy(avatarStyle = "$e|0xFF00A884|Classic") } },
                                    label = { Text(e, fontSize = 18.sp) }
                                )
                            }
                        }
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(t("الاسم الظاهر", "Display Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = about, onValueChange = { if (it.length <= 139) about = it }, label = { Text(t("النبذة (${about.length}/139)", "About (${about.length}/139)")) }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text(t("اسم المستخدم @username", "Username (@handle)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = usernameKey, onValueChange = { usernameKey = it }, label = { Text(t("مفتاح اسم المستخدم (Username Key - اختياري)", "Username Key (optional spam shield)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(t("رقم الهاتف (اختياري تماماً)", "Phone Number (optional)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onSaveProfile(name.trim(), about.trim(), phone.trim(), username.trim())
                                onUpdateExtPrefs { it.copy(usernameKey = usernameKey.trim()) }
                                onToast(t("تم حفظ الملف الشخصي", "Profile saved"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(t("حفظ التعديلات", "Save Changes")) }
                    }
                }
            }

            // Passkeys, Dual Accounts, Click-to-Chat
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Key, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t("مفاتيح المرور (Passkeys)", "Passkeys Sign-in"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(t("تسجيل دخول سريع بالبصمة بدون كلمة مرور", "Fast biometric login without passwords"), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                            }
                            Switch(checked = extPrefs.passkeyEnabled, onCheckedChange = { on -> onUpdateExtPrefs { it.copy(passkeyEnabled = on) } })
                        }

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("الحساب النشط:", "Active Account:"), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            FilterChip(selected = extPrefs.activeAccountSlot == 0, onClick = { onUpdateExtPrefs { it.copy(activeAccountSlot = 0) } }, label = { Text(t("شخصي", "Personal")) })
                            Spacer(Modifier.width(6.dp))
                            FilterChip(selected = extPrefs.activeAccountSlot == 1, onClick = { onUpdateExtPrefs { it.copy(activeAccountSlot = 1) } }, label = { Text(t("عمل", "Work")) })
                        }

                        OutlinedButton(
                            onClick = { onCopyText("https://digitalchat.app/u/${username.removePrefix("@")}") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(t("نسخ رابط المحادثة المباشرة (Click-to-Chat)", "Copy Click-to-Chat Link"))
                        }

                        OutlinedButton(onClick = { showTransferQr = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(t("نقل المحادثات لجهاز جديد (QR)", "Transfer Chats to New Device"))
                        }

                        OutlinedButton(
                            onClick = {
                                val report = "DigitalChat Account Report | user=@$username | email=${user.email} | passkey=${extPrefs.passkeyEnabled}"
                                onCopyText(report)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(t("طلب تقرير معلومات الحساب", "Request Account Info Report"))
                        }
                    }
                }
            }

            // Security Alerts Log
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = colors.primaryAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(t("سجل تنبيهات الأمان", "Security Alerts Log"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
            items(securityAlerts, key = { it.id }) { a ->
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(a.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(a.detail, style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                        }
                        Text(formatTimeShort(a.timestamp), style = MaterialTheme.typography.labelSmall, color = colors.subtitle)
                    }
                }
            }

            // Delete account
            item {
                OutlinedButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = colors.danger)
                    Spacer(Modifier.width(8.dp))
                    Text(t("حذف الحساب والخروج", "Delete Account / Sign Out"), color = colors.danger)
                }
            }
        }
    }

    if (showTransferQr) {
        AlertDialog(
            onDismissRequest = { showTransferQr = false },
            title = { Text(t("نقل المحادثات بالرمز المربع", "QR Chat Transfer")) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    DeterministicQrCode(seed = "transfer:${user.id}:${System.currentTimeMillis() / 60000}", modifier = Modifier.size(180.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(t("امسح من جهازك الجديد لنقل الرسائل محلياً دون سحابة", "Scan on new device for local peer-to-peer transfer"), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showTransferQr = false }) { Text(t("إغلاق", "Close")) } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(t("تأكيد حذف الحساب", "Confirm Account Deletion")) },
            text = { Text(t("هل أنت متأكد من تسجيل الخروج وحذف الجلسة الحالية؟", "Are you sure you want to sign out and clear the current session?")) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteAccount()
                }) { Text(t("نعم، متابعة", "Confirm"), color = colors.danger) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }
}
