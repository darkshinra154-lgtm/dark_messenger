package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sync.SyncConnectionState
import com.example.i18n.AppStrings
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.LocalChatColors
import com.example.ui.theme.PendingAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AvatarBadge(
    initials: String,
    colorIndex: Int,
    size: Dp = 50.dp,
    isOnline: Boolean = false,
    hasStatusRing: Boolean = false,
    isStatusViewed: Boolean = false,
    modifier: Modifier = Modifier
) {
    val chatColors = LocalChatColors.current
    val bgColor = AvatarColors[Math.floorMod(colorIndex, AvatarColors.size)]
    val ringColor = when {
        hasStatusRing && !isStatusViewed -> chatColors.primaryAccent
        hasStatusRing && isStatusViewed -> chatColors.subtitle.copy(alpha = 0.45f)
        else -> Color.Transparent
    }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (hasStatusRing) Modifier
                        .border(2.5.dp, ringColor, CircleShape)
                        .padding(3.dp)
                    else Modifier
                )
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials.take(2),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp
            )
        }
        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size * 0.27f)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(chatColors.primaryAccent)
            )
        }
    }
}

@Composable
fun MessageStatusTicks(
    status: String,
    modifier: Modifier = Modifier,
    size: Dp = 15.dp
) {
    val colors = LocalChatColors.current
    when (status) {
        "PENDING" -> Icon(
            imageVector = Icons.Rounded.AccessTime,
            contentDescription = "Pending sync",
            tint = colors.pendingAmber,
            modifier = modifier.size(size - 1.dp)
        )
        "SENT" -> Icon(
            imageVector = Icons.Rounded.Done,
            contentDescription = "Sent",
            tint = colors.deliveredTick,
            modifier = modifier.size(size)
        )
        "DELIVERED" -> Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = "Delivered",
            tint = colors.deliveredTick,
            modifier = modifier.size(size)
        )
        else -> Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = "Read",
            tint = colors.readTick,
            modifier = modifier.size(size)
        )
    }
}

@Composable
fun SyncStatusChip(
    state: SyncConnectionState,
    pendingCount: Int,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalChatColors.current
    val bg by animateColorAsState(
        when (state) {
            SyncConnectionState.SYNCED -> colors.primaryAccent.copy(alpha = 0.14f)
            SyncConnectionState.SYNCING, SyncConnectionState.CONNECTING -> PendingAmber.copy(alpha = 0.16f)
            SyncConnectionState.OFFLINE -> colors.chipUnselectedBg
        },
        label = "syncChipBg"
    )
    val fg = when (state) {
        SyncConnectionState.SYNCED -> colors.primaryAccent
        SyncConnectionState.SYNCING, SyncConnectionState.CONNECTING -> PendingAmber
        SyncConnectionState.OFFLINE -> colors.subtitle
    }
    val label = when (state) {
        SyncConnectionState.SYNCED -> strings.syncSynced
        SyncConnectionState.SYNCING -> strings.syncSyncing
        SyncConnectionState.CONNECTING -> strings.syncConnecting
        SyncConnectionState.OFFLINE -> if (pendingCount > 0) "${strings.syncOffline} ($pendingCount)" else strings.syncOffline
    }
    val infinite = rememberInfiniteTransition(label = "spin")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Restart),
        label = "syncAngle"
    )

    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = when (state) {
                    SyncConnectionState.SYNCED -> Icons.Rounded.CloudDone
                    SyncConnectionState.SYNCING, SyncConnectionState.CONNECTING -> Icons.Rounded.Sync
                    SyncConnectionState.OFFLINE -> Icons.Rounded.CloudOff
                },
                contentDescription = label,
                tint = fg,
                modifier = Modifier
                    .size(14.dp)
                    .then(
                        if (state == SyncConnectionState.SYNCING || state == SyncConnectionState.CONNECTING)
                            Modifier.rotate(angle)
                        else Modifier
                    )
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1
            )
        }
    }
}

/**
 * Renders WhatsApp-style inline markdown: *bold*, _italic_, ~strike~, `code`, and highlights @mentions.
 */
fun formatWhatsAppText(raw: String, mentionColor: Color): AnnotatedString = buildAnnotatedString {
    append(raw)
    // *bold*
    Regex("\\*([^*\\n]+)\\*").findAll(raw).forEach { m ->
        addStyle(SpanStyle(fontWeight = FontWeight.Bold), m.range.first, m.range.last + 1)
    }
    // _italic_
    Regex("_([^_\\n]+)_").findAll(raw).forEach { m ->
        addStyle(SpanStyle(fontStyle = FontStyle.Italic), m.range.first, m.range.last + 1)
    }
    // ~strike~
    Regex("~([^~\\n]+)~").findAll(raw).forEach { m ->
        addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), m.range.first, m.range.last + 1)
    }
    // `code`
    Regex("`([^`\\n]+)`").findAll(raw).forEach { m ->
        addStyle(SpanStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium), m.range.first, m.range.last + 1)
    }
    // @mentions & @all
    Regex("@[\\p{L}0-9_]+").findAll(raw).forEach { m ->
        addStyle(SpanStyle(color = mentionColor, fontWeight = FontWeight.SemiBold), m.range.first, m.range.last + 1)
    }
}

@Composable
fun ChatWallpaperCanvas(modifier: Modifier = Modifier) {
    val colors = LocalChatColors.current
    Canvas(modifier = modifier.background(colors.wallpaperBg)) {
        val step = 64.dp.toPx()
        val pattern = colors.wallpaperPattern
        var y = step / 2f
        var row = 0
        while (y < size.height) {
            var x = if (row % 2 == 0) step / 2f else step
            while (x < size.width) {
                drawCircle(color = pattern, radius = 6.dp.toPx(), center = Offset(x, y), style = Stroke(1.3.dp.toPx()))
                drawCircle(color = pattern.copy(alpha = pattern.alpha * 0.6f), radius = 1.8.dp.toPx(), center = Offset(x + step * 0.35f, y - step * 0.25f))
                x += step * 1.4f
            }
            y += step * 1.15f
            row++
        }
    }
}

@Composable
fun DeterministicQrCode(seed: String, modifier: Modifier = Modifier, fgColor: Color = Color(0xFF111B21)) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val grid = 17
            val cell = size.minDimension / grid
            fun drawFinder(gx: Int, gy: Int) {
                drawRect(fgColor, Offset(gx * cell, gy * cell), androidx.compose.ui.geometry.Size(5 * cell, 5 * cell), style = Stroke(cell * 0.8f))
                drawRect(fgColor, Offset((gx + 1.5f) * cell, (gy + 1.5f) * cell), androidx.compose.ui.geometry.Size(2 * cell, 2 * cell))
            }
            drawFinder(0, 0)
            drawFinder(grid - 5, 0)
            drawFinder(0, grid - 5)
            val hashBase = seed.hashCode()
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val inFinder = (r < 6 && c < 6) || (r < 6 && c >= grid - 6) || (r >= grid - 6 && c < 6)
                    if (!inFinder) {
                        val v = (hashBase xor (r * 31 + c * 97)).hashCode()
                        if ((v and 3) == 0 || (v and 5) == 5) {
                            drawRect(fgColor, Offset(c * cell, r * cell), androidx.compose.ui.geometry.Size(cell * 0.9f, cell * 0.9f))
                        }
                    }
                }
            }
        }
    }
}

fun formatTimeShort(ts: Long): String {
    if (ts <= 0L) return ""
    val now = System.currentTimeMillis()
    val diffHours = (now - ts) / 3_600_000L
    return if (diffHours < 24L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
    } else if (diffHours < 48L) {
        "Yesterday"
    } else {
        SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(ts))
    }
}

fun formatDuration(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return String.format(Locale.US, "%d:%02d", m, s)
}

fun formatFollowers(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000f)
    count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000f)
    else -> count.toString()
}
