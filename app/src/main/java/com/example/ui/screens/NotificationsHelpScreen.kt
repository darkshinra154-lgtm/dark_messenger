package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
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
import com.example.data.local.MessageTemplateEntity
import com.example.data.prefs.ExtendedPrefs
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsHelpScreen(
    extPrefs: ExtendedPrefs,
    templates: List<MessageTemplateEntity>,
    serverUrl: String,
    isRtl: Boolean,
    onBack: () -> Unit,
    onUpdatePrefs: ((ExtendedPrefs) -> ExtendedPrefs) -> Unit,
    onAddTemplate: (title: String, body: String) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    fun t(ar: String, en: String) = if (isRtl) ar else en

    var faqQuery by remember { mutableStateOf("") }
    var showAddTpl by remember { mutableStateOf(false) }

    val faqs = listOf(
        t("كيف تعمل المزامنة بدون إنترنت؟", "How does offline-first sync work?") to
            t("تُحفظ كل رسائلك في قاعدة بيانات Room محلياً وتوضع في طابور Outbox ثم تُزامن تلقائياً فور عودة خادم Node.js.", "All messages are saved locally in Room and queued in Outbox, syncing automatically once the Node.js server returns."),
        t("كيف أفعّل مساعد Gemini الذكي؟", "How do I enable Gemini AI?") to
            t("أضف GEMINI_API_KEY في ملف server/.env وأعد تشغيل خادم Node.js دون الحاجة لأي Firebase.", "Set GEMINI_API_KEY inside server/.env and restart Node.js — zero Firebase required."),
        t("هل رقم الهاتف إلزامي؟", "Is phone number mandatory?") to
            t("لا، رقم الهاتف اختياري تماماً؛ يمكنك التسجيل بالبريد وكلمة المرور أو Google OAuth عبر Passport.js.", "No, phone number is strictly optional; use email/password or Google OAuth via Passport.js.")
    ).filter { faqQuery.isBlank() || it.first.contains(faqQuery, true) || it.second.contains(faqQuery, true) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("الإشعارات وإمكانية الوصول والمساعدة", "Notifications, Access & Help"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notif_help_back")) {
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
            // Unit 14 Notifications
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("مركز الإشعارات", "Notifications Center"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Digital Chime", "Emerald Pulse", "Silent").forEach { tone ->
                                FilterChip(selected = extPrefs.notifTone == tone, onClick = { onUpdatePrefs { it.copy(notifTone = tone) } }, label = { Text(tone) })
                            }
                        }
                        NotifSwitch(t("الاهتزاز", "Vibration"), extPrefs.notifVibrate) { on -> onUpdatePrefs { it.copy(notifVibrate = on) } }
                        NotifSwitch(t("الإشعارات المنبثقة (Popups)", "Popup Notifications"), extPrefs.notifPopups) { on -> onUpdatePrefs { it.copy(notifPopups = on) } }
                        NotifSwitch(t("كتم إشارات @all", "Mute @all Mentions"), extPrefs.notifMuteAllMentions) { on -> onUpdatePrefs { it.copy(notifMuteAllMentions = on) } }
                        NotifSwitch(t("إبراز المهم فقط (Highlights)", "Highlights Only Mode"), extPrefs.notifHighlightsOnly) { on -> onUpdatePrefs { it.copy(notifHighlightsOnly = on) } }
                    }
                }
            }

            // Unit 23 Localization & Accessibility
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("خيارات التوقيت واللغة", "Date & Numeral Formats"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        NotifSwitch(t("استخدام التاريخ الهجري", "Hijri Calendar Display"), extPrefs.useHijriDate) { on -> onUpdatePrefs { it.copy(useHijriDate = on) } }
                        NotifSwitch(t("الأرقام العربية المشرقية (١٢٣)", "Arabic-Indic Numerals (١٢٣)"), extPrefs.useArabicNumerals) { on -> onUpdatePrefs { it.copy(useArabicNumerals = on) } }
                        NotifSwitch(t("نظام 24 ساعة", "24-Hour Time Format"), extPrefs.use24HourTime) { on -> onUpdatePrefs { it.copy(use24HourTime = on) } }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("إمكانية الوصول", "Accessibility"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        NotifSwitch(t("تباين عالٍ للنصوص", "High Contrast Mode"), extPrefs.highContrast) { on -> onUpdatePrefs { it.copy(highContrast = on) } }
                        NotifSwitch(t("تقليل الحركات والانتقالات", "Reduce Motion"), extPrefs.reduceMotion) { on -> onUpdatePrefs { it.copy(reduceMotion = on) } }
                    }
                }
            }

            // Unit 26 Personal Message Templates
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(t("قوالب الرسائل الشخصية", "Personal Message Templates"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showAddTpl = true }) { Text(t("إضافة قالب", "Add")) }
                }
            }
            items(templates, key = { it.id }) { tpl ->
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tpl.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(tpl.body, style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                        }
                        IconButton(onClick = { onDeleteTemplate(tpl.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = t("حذف", "Delete"), tint = colors.danger)
                        }
                    }
                }
            }

            // Unit 24 Help Center & Diagnostics
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("مركز المساعدة والتشخيص", "Help Center & Diagnostics"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        OutlinedTextField(
                            value = faqQuery,
                            onValueChange = { faqQuery = it },
                            label = { Text(t("ابحث في الأسئلة الشائعة...", "Search FAQ...")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        faqs.forEach { (q, a) ->
                            Text(q, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(a, style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                        }
                        Text(
                            t("الإصدار: Digital Chat 2.0 (2026) • الخادم: $serverUrl", "Version: Digital Chat 2.0 (2026) • Server: $serverUrl"),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent
                        )
                        OutlinedButton(
                            onClick = { onToast(t("تم تسجيل تقرير التشخيص بنجاح", "Bug diagnostic report logged")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(t("الإبلاغ عن مشكلة تقنية", "Report a Bug"))
                        }
                    }
                }
            }
        }
    }

    if (showAddTpl) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTpl = false },
            title = { Text(t("قالب رسالة جديد", "New Message Template")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(t("العنوان", "Title")) }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text(t("النص", "Body")) }, maxLines = 3)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        onAddTemplate(title, body)
                        showAddTpl = false
                    }
                }) { Text(t("حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showAddTpl = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }
}

@Composable
private fun NotifSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
