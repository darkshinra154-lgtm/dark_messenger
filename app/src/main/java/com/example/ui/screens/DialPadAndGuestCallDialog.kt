package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalChatColors

@Composable
fun DialPadDialog(
    isRtl: Boolean,
    onDismiss: () -> Unit,
    onDial: (number: String, isVideo: Boolean) -> Unit
) {
    val colors = LocalChatColors.current
    fun t(ar: String, en: String) = if (isRtl) ar else en
    var number by remember { mutableStateOf("") }
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("*", "0", "#")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t("لوحة الاتصال السريع", "Dial Pad"), fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Text(
                        number.ifBlank { t("أدخل الرقم...", "Enter number...") },
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    if (number.isNotEmpty()) {
                        IconButton(onClick = { number = number.dropLast(1) }) {
                            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = t("مسح", "Delete"))
                        }
                    }
                }
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        row.forEach { digit ->
                            Surface(
                                onClick = { number += digit },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(digit, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { if (number.isNotBlank()) { onDial(number, false); onDismiss() } },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(t("صوت", "Audio"))
                    }
                    Button(
                        onClick = { if (number.isNotBlank()) { onDial(number, true); onDismiss() } },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent)
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(t("فيديو", "Video"))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(t("إغلاق", "Close")) } }
    )
}
