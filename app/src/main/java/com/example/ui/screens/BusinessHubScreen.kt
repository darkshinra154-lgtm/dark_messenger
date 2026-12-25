package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessLabelEntity
import com.example.data.local.CatalogItemEntity
import com.example.data.local.QuickReplyEntity
import com.example.data.prefs.ExtendedPrefs
import com.example.ui.theme.LocalChatColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BusinessHubScreen(
    extPrefs: ExtendedPrefs,
    catalog: List<CatalogItemEntity>,
    quickReplies: List<QuickReplyEntity>,
    labels: List<BusinessLabelEntity>,
    isRtl: Boolean,
    onBack: () -> Unit,
    onUpdatePrefs: ((ExtendedPrefs) -> ExtendedPrefs) -> Unit,
    onAddCatalogItem: (name: String, price: Double, desc: String) -> Unit,
    onUpdateCart: (CatalogItemEntity, Int) -> Unit,
    onAddQuickReply: (shortcut: String, text: String) -> Unit,
    onAddLabel: (name: String, colorHex: Long) -> Unit,
    onSendOrderSummary: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalChatColors.current
    var showAddProduct by remember { mutableStateOf(false) }
    var showAddReply by remember { mutableStateOf(false) }
    var showAddLabel by remember { mutableStateOf(false) }

    fun t(ar: String, en: String) = if (isRtl) ar else en
    val cartTotal = remember(catalog) { catalog.sumOf { it.price * it.inCartQty } }
    val cartCount = remember(catalog) { catalog.sumOf { it.inCartQty } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(t("مركز الأعمال (Business)", "Business Hub"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("business_back_btn")) {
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
            // Profile & toggles
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(t("وضع حساب الأعمال", "Business Mode"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (extPrefs.businessVerified) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text("${extPrefs.businessCategory} • ${extPrefs.businessHours}", style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                            }
                            Switch(
                                checked = extPrefs.businessMode,
                                onCheckedChange = { on -> onUpdatePrefs { it.copy(businessMode = on) } }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(t("شارة التوثيق (Meta Verified)", "Verified Badge"), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = extPrefs.businessVerified,
                                onCheckedChange = { on -> onUpdatePrefs { it.copy(businessVerified = on) } }
                            )
                        }
                        HorizontalDivider(color = colors.divider)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t("رسالة الترحيب التلقائية", "Greeting Message"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(extPrefs.businessGreeting, style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                            }
                            Switch(
                                checked = extPrefs.businessGreetingEnabled,
                                onCheckedChange = { on -> onUpdatePrefs { it.copy(businessGreetingEnabled = on) } }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t("رسالة خارج أوقات العمل", "Away Message"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(extPrefs.businessAway, style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                            }
                            Switch(
                                checked = extPrefs.businessAwayEnabled,
                                onCheckedChange = { on -> onUpdatePrefs { it.copy(businessAwayEnabled = on) } }
                            )
                        }
                    }
                }
            }

            // Analytics card
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.chipSelectedBg), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Analytics, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t("إحصائيات الأعمال (اليوم)", "Business Analytics"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(t("مرسلة: 128 • مستلمة: 124 • مقروءة: 112 • سريعة: 42", "Sent: 128 • Delivered: 124 • Read: 112 • Replied: 42"), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                        }
                    }
                }
            }

            // Catalog
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(t("الكتالوج وسلة الطلبات", "Catalog & Cart"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showAddProduct = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(t("منتج", "Item"))
                    }
                }
            }
            items(catalog, key = { it.id }) { prod ->
                Card(colors = CardDefaults.cardColors(containerColor = colors.cardElevated), shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(prod.description, style = MaterialTheme.typography.bodySmall, color = colors.subtitle, maxLines = 1)
                            Text("${prod.price} ${prod.currency}", style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { onUpdateCart(prod, -1) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = t("تقليل", "Decrease"))
                        }
                        Text(prod.inCartQty.toString(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onUpdateCart(prod, 1) }) {
                            Icon(Icons.Rounded.Add, contentDescription = t("زيادة", "Increase"))
                        }
                    }
                }
            }

            if (cartCount > 0) {
                item {
                    Button(
                        onClick = {
                            val lines = catalog.filter { it.inCartQty > 0 }.joinToString("\n") { "- ${it.name} x${it.inCartQty} = ${it.price * it.inCartQty}" }
                            onSendOrderSummary("🛒 Order ($cartCount items):\n$lines\nTotal: $cartTotal USD")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(t("إرسال ملخص الطلب ($cartCount — $$cartTotal)", "Send Order Summary ($cartCount — $$cartTotal)"))
                    }
                }
            }

            // Quick replies
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(t("الردود السريعة (اختصار /)", "Quick Replies (/shortcuts)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showAddReply = true }) { Text(t("إضافة", "Add")) }
                }
            }
            items(quickReplies, key = { it.id }) { qr ->
                Surface(color = colors.cardElevated, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("/${qr.shortcut}", style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                        Text(qr.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Labels
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(t("التصنيفات الملونة", "Colored Labels"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { showAddLabel = true }) { Text(t("تصنيف", "Label")) }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    labels.forEach { lbl ->
                        AssistChip(
                            onClick = {},
                            leadingIcon = { Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(lbl.colorHex))) },
                            label = { Text(lbl.name) }
                        )
                    }
                }
            }
        }
    }

    if (showAddProduct) {
        var name by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddProduct = false },
            title = { Text(t("إضافة منتج للكتالوج", "Add Catalog Item")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(t("اسم المنتج", "Item name")) }, singleLine = true)
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text(t("السعر (USD)", "Price (USD)")) }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(t("الوصف", "Description")) })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = price.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && p >= 0.0) {
                        onAddCatalogItem(name, p, desc)
                        showAddProduct = false
                    }
                }) { Text(t("حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showAddProduct = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    if (showAddReply) {
        var sc by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddReply = false },
            title = { Text(t("إضافة رد سريع", "Add Quick Reply")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sc, onValueChange = { sc = it }, label = { Text(t("الاختصار (بدون /)", "Shortcut (no /)")) }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text(t("نص الرد", "Reply text")) }, maxLines = 3)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (sc.isNotBlank() && body.isNotBlank()) {
                        onAddQuickReply(sc, body)
                        showAddReply = false
                    }
                }) { Text(t("حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showAddReply = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    if (showAddLabel) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddLabel = false },
            title = { Text(t("إضافة تصنيف", "Add Label")) },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(t("اسم التصنيف", "Label name")) }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onAddLabel(name, 0xFF00A884)
                        showAddLabel = false
                    }
                }) { Text(t("حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showAddLabel = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }
}
