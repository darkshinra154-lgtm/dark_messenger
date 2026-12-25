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
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.example.data.local.LinkedDeviceEntity
import com.example.ui.components.DeterministicQrCode
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkedDevicesScreen(
    devices: List<LinkedDeviceEntity>,
    isRtl: Boolean,
    onBack: () -> Unit,
    onLinkDevice: (name: String, platform: String) -> Unit,
    onRemoveDevice: (String) -> Unit,
    onLogoutAll: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    fun t(ar: String, en: String) = if (isRtl) ar else en
    var showLink by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("الأجهزة المرتبطة (${devices.size}/4)", "Linked Devices (${devices.size}/4)"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("linked_devices_back")) {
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
                Card(colors = CardDefaults.cardColors(containerColor = colors.primaryAccent.copy(alpha = 0.12f)), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        DeterministicQrCode(seed = "link:${devices.size}:dc", modifier = Modifier.size(160.dp))
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { showLink = true },
                            enabled = devices.size < 4,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(t("ربط جهاز جديد", "Link a Device"))
                        }
                    }
                }
            }
            items(devices, key = { it.id }) { d ->
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Devices, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(d.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${d.platform} • ${if (d.isPrimary) t("أساسي", "Primary") else formatTimeShort(d.lastActiveAt)}", style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                        }
                        if (!d.isPrimary) {
                            TextButton(onClick = { onRemoveDevice(d.id) }) {
                                Text(t("فصل", "Remove"), color = colors.danger)
                            }
                        }
                    }
                }
            }
            if (devices.any { !it.isPrimary }) {
                item {
                    OutlinedButton(onClick = onLogoutAll, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Logout, contentDescription = null, tint = colors.danger)
                        Spacer(Modifier.width(8.dp))
                        Text(t("تسجيل الخروج من كل الأجهزة الثانوية", "Log out all companion devices"), color = colors.danger)
                    }
                }
            }
        }
    }

    if (showLink) {
        var devName by remember { mutableStateOf("Digital Chat Web") }
        var platform by remember { mutableStateOf("Chrome / Desktop") }
        AlertDialog(
            onDismissRequest = { showLink = false },
            title = { Text(t("إضافة جهاز مرتبط", "Link Companion Device")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = devName, onValueChange = { devName = it }, label = { Text(t("اسم الجهاز", "Device name")) }, singleLine = true)
                    OutlinedTextField(value = platform, onValueChange = { platform = it }, label = { Text(t("النظام/المتصفح", "Platform")) }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (devName.isNotBlank()) {
                        onLinkDevice(devName, platform)
                        showLink = false
                    }
                }) { Text(t("ربط الآن", "Link")) }
            },
            dismissButton = { TextButton(onClick = { showLink = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }
}
