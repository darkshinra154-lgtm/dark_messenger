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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AiMessageEntity
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    messages: List<AiMessageEntity>,
    isBusy: Boolean,
    isRtl: Boolean,
    onBack: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    var draft by remember { mutableStateOf("") }

    fun t(ar: String, en: String) = if (isRtl) ar else en
    val suggestions = listOf(
        t("لخّص أهم أولويات اليوم", "Summarize today's priorities"),
        t("اكتب رسالة احترافية لتأجيل اجتماع", "Draft a polite meeting reschedule message"),
        t("ترجم للإنجليزية: أهلاً وسهلاً بك في ديجيتال شات", "Translate to Arabic: Welcome to Digital Chat"),
        t("اقترح أفكار لفعالية فريق", "Suggest team event ideas")
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(colors.primaryAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(t("مساعد Gemini الذكي", "Gemini Assistant"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(t("عبر خادم Node.js الآمن", "Via secure Node.js proxy"), style = MaterialTheme.typography.labelSmall, color = colors.subtitle)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = t("رجوع", "Back"))
                    }
                },
                actions = {
                    IconButton(onClick = onClearHistory, modifier = Modifier.testTag("ai_clear_btn")) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = t("مسح السجل", "Clear history"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.topBarBg)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).imePadding()) {
            Surface(
                color = colors.primaryAccent.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    t(
                        "ملاحظة الخصوصية: لا يوجد أي مفتاح API داخل التطبيق. لتفعيل ردود Gemini الحية، أضف GEMINI_API_KEY في ملف server/.env وشغّل خادم Node.js.",
                        "Privacy notice: Zero API keys inside the APK. Set GEMINI_API_KEY in server/.env and run the Node.js server for live Gemini replies."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.subtitle,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(t("كيف يمكنني مساعدتك اليوم؟", "How can I help you today?"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                t("اسأل، لخّص، ترجم، أو أعد صياغة رسائلك.", "Ask, summarize, translate, or rewrite your messages."),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.subtitle
                            )
                        }
                    }
                }
                items(messages, key = { it.id }) { m ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (m.isFromUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (m.isFromUser) colors.outgoingBubble else colors.incomingBubble,
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Text(
                                m.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (m.isFromUser) colors.outgoingText else colors.incomingText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                if (isBusy) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = colors.primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(t("جاري الاتصال بـ Gemini...", "Contacting Gemini..."), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                        }
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(suggestions) { s ->
                    AssistChip(onClick = { onSendPrompt(s) }, label = { Text(s, maxLines = 1) })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(t("اكتب سؤالك للمساعد...", "Ask Gemini anything...")) },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                    maxLines = 3
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (draft.isNotBlank() && !isBusy) {
                            onSendPrompt(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.primaryAccent)
                        .testTag("ai_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = t("إرسال", "Send"), tint = colors.badgeText)
                }
            }
        }
    }
}
