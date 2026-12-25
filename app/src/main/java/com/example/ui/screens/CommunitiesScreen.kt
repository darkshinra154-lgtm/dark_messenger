package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CommunityEntity
import com.example.ui.components.DeterministicQrCode
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunitiesScreen(
    communities: List<CommunityEntity>,
    isRtl: Boolean,
    onBack: () -> Unit,
    onCreateCommunity: (name: String, description: String, guidelines: String) -> Unit,
    onCopyInvite: (String) -> Unit,
    onOpenAnnouncementChat: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    var showCreate by remember { mutableStateOf(false) }
    var qrCommunity by remember { mutableStateOf<CommunityEntity?>(null) }

    fun t(ar: String, en: String) = if (isRtl) ar else en

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("المجتمعات", "Communities"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("communities_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = t("رجوع", "Back"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.topBarBg)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreate = true },
                containerColor = colors.primaryAccent,
                contentColor = colors.badgeText,
                modifier = Modifier.testTag("create_community_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = t("مجتمع جديد", "New community"))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = colors.primaryAccent.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                t("اجمع المجموعات في مكان واحد", "Organize related groups together"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                t("حتى 100 مجموعة فرعية و 2000 عضو مع إعلانات موحدة وقواعد واضحة.", "Up to 100 sub-groups & 2,000 members with announcements & rules."),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.subtitle
                            )
                        }
                    }
                }
            }

            items(communities, key = { it.id }) { comm ->
                val subGroups = remember(comm.subGroupNames) {
                    comm.subGroupNames.split("|").filter { it.isNotBlank() }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.cardElevated),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("community_card_${comm.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.primaryAccent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = colors.primaryAccent)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(comm.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    t("${comm.memberCount} عضو • ${subGroups.size.coerceAtLeast(1)}/100 مجموعة", "${comm.memberCount} members • ${subGroups.size.coerceAtLeast(1)}/100 groups"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.subtitle
                                )
                            }
                            IconButton(onClick = { qrCommunity = comm }) {
                                Icon(Icons.Rounded.QrCode2, contentDescription = t("رمز QR", "QR Code"), tint = colors.primaryAccent)
                            }
                        }

                        if (comm.description.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(comm.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = colors.chipSelectedBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenAnnouncementChat(comm.name) }
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(t("مجموعة الإعلانات", "Announcement Group"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        comm.latestAnnouncement.ifBlank { t("لا توجد إعلانات حالياً", "No announcements yet") },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.subtitle,
                                        maxLines = 2
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = colors.divider)
                        Spacer(Modifier.height(8.dp))

                        subGroups.forEach { sg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenAnnouncementChat(sg) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(8.dp).clip(CircleShape).background(colors.primaryAccent)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(sg, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(t("فتح", "Open"), style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                t("الإرشادات: ", "Guidelines: ") + comm.guidelines,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.subtitle,
                                maxLines = 2,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onCopyInvite("https://digitalchat.app/community/${comm.inviteCode}") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(t("نسخ رابط الدعوة (${comm.inviteCode})", "Copy Invite Link (${comm.inviteCode})"))
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var guide by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(t("إنشاء مجتمع جديد", "New Community")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(t("اسم المجتمع", "Community name")) }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(t("الوصف", "Description")) }, maxLines = 3)
                    OutlinedTextField(value = guide, onValueChange = { guide = it }, label = { Text(t("إرشادات المجتمع", "Guidelines")) }, maxLines = 2)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateCommunity(name, desc, guide)
                            showCreate = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_create_community")
                ) { Text(t("إنشاء", "Create")) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    qrCommunity?.let { comm ->
        AlertDialog(
            onDismissRequest = { qrCommunity = null },
            title = { Text(comm.name) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    DeterministicQrCode(seed = "community:${comm.inviteCode}", modifier = Modifier.size(190.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(comm.inviteCode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onCopyInvite("https://digitalchat.app/community/${comm.inviteCode}")
                    qrCommunity = null
                }) { Text(t("نسخ الرابط", "Copy Link")) }
            },
            dismissButton = { TextButton(onClick = { qrCommunity = null }) { Text(t("إغلاق", "Close")) } }
        )
    }
}
