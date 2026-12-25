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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FamilyRestroom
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.prefs.ExtendedPrefs
import com.example.ui.components.DeterministicQrCode
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentalControlsScreen(
    extPrefs: ExtendedPrefs,
    isRtl: Boolean,
    onBack: () -> Unit,
    onUpdatePrefs: ((ExtendedPrefs) -> ExtendedPrefs) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    fun t(ar: String, en: String) = if (isRtl) ar else en

    var unlocked by remember { mutableStateOf(!extPrefs.parentalEnabled) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var teenHandle by remember(extPrefs.parentalTeenHandle) { mutableStateOf(extPrefs.parentalTeenHandle) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("رقابة الوالدين وحسابات القُصّر", "Parental Controls"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("parental_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = t("رجوع", "Back"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.topBarBg)
            )
        }
    ) { padding ->
        if (!unlocked) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text(t("أدخل رمز PIN للوالدين (الافتراضي: 1234)", "Enter Parent PIN (default: 1234)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it; pinError = false },
                    isError = pinError,
                    label = { Text("PIN") },
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (pinInput == extPrefs.parentalPin) unlocked = true else pinError = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent)
                ) { Text(t("فتح الإعدادات", "Unlock")) }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t("تفعيل قفل رقابة الوالدين", "Enable Parental Lock"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(t("يتطلب PIN عند تعديل الخصوصية أو الانضمام لمجموعات", "Requires PIN to alter privacy settings"), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                            }
                            Switch(
                                checked = extPrefs.parentalEnabled,
                                onCheckedChange = { on -> onUpdatePrefs { it.copy(parentalEnabled = on) } }
                            )
                        }
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(t("ربط حساب الابن/المراهق", "Link Teen Account"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(
                                value = teenHandle,
                                onValueChange = { teenHandle = it },
                                label = { Text(t("معرّف الحساب @handle", "Teen @handle")) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Button(
                                onClick = { onUpdatePrefs { it.copy(parentalTeenHandle = teenHandle.trim()) } },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(t("حفظ الربط", "Save Link")) }
                            DeterministicQrCode(seed = "parental:${teenHandle.ifBlank { "digitalchat" }}", modifier = Modifier.size(160.dp))
                            Text(t("امسح هذا الرمز من جهاز الابن لإتمام الربط الآمن", "Scan from teen device to link securely"), style = MaterialTheme.typography.labelSmall, color = colors.subtitle)
                        }
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(t("تنبيه عند الانضمام لمجموعة جديدة", "Alert on new group join"), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = extPrefs.parentalGroupAlerts,
                                    onCheckedChange = { on -> onUpdatePrefs { it.copy(parentalGroupAlerts = on) } }
                                )
                            }
                            Text(t("حد محتوى المساعد الذكي (Gemini):", "AI Content Limit:"), style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("13+", "Restricted", "Off").forEach { mode ->
                                    FilterChip(
                                        selected = extPrefs.parentalAiLimit == mode,
                                        onClick = { onUpdatePrefs { it.copy(parentalAiLimit = mode) } },
                                        label = { Text(mode) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
