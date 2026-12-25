package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ChatPalette(
    val isDark: Boolean,
    val primaryAccent: Color,
    val outgoingBubble: Color,
    val incomingBubble: Color,
    val outgoingText: Color,
    val incomingText: Color,
    val wallpaperBg: Color,
    val wallpaperPattern: Color,
    val navBarBg: Color,
    val topBarBg: Color,
    val composerBg: Color,
    val divider: Color,
    val subtitle: Color,
    val readTick: Color,
    val deliveredTick: Color,
    val pendingAmber: Color,
    val danger: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val chipSelectedBg: Color,
    val chipUnselectedBg: Color,
    val systemBubbleBg: Color,
    val cardElevated: Color
)

private val LightChatPalette = ChatPalette(
    isDark = false,
    primaryAccent = EmeraldLight,
    outgoingBubble = EmeraldSoftLight,
    incomingBubble = Color.White,
    outgoingText = LightTextPrimary,
    incomingText = LightTextPrimary,
    wallpaperBg = LightWallpaper,
    wallpaperPattern = Color(0x14000000),
    navBarBg = Color.White,
    topBarBg = Color.White,
    composerBg = LightComposerBg,
    divider = LightDivider,
    subtitle = LightTextSecondary,
    readTick = ReadTickBlue,
    deliveredTick = Color(0xFF8696A0),
    pendingAmber = PendingAmber,
    danger = DangerRed,
    badgeBg = EmeraldLight,
    badgeText = Color.White,
    chipSelectedBg = EmeraldContainerLight,
    chipUnselectedBg = LightSurfaceVariant,
    systemBubbleBg = Color(0xFFE7F3FF),
    cardElevated = Color.White
)

private val DarkChatPalette = ChatPalette(
    isDark = true,
    primaryAccent = EmeraldDark,
    outgoingBubble = EmeraldSoftDark,
    incomingBubble = DarkBubbleIncoming,
    outgoingText = DarkTextPrimary,
    incomingText = DarkTextPrimary,
    wallpaperBg = DarkWallpaper,
    wallpaperPattern = Color(0x0DFFFFFF),
    navBarBg = DarkSurface,
    topBarBg = DarkSurface,
    composerBg = DarkComposerBg,
    divider = DarkDivider,
    subtitle = DarkTextSecondary,
    readTick = ReadTickBlue,
    deliveredTick = DarkTextSecondary,
    pendingAmber = PendingAmber,
    danger = DangerRed,
    badgeBg = EmeraldDark,
    badgeText = Color(0xFF061B15),
    chipSelectedBg = EmeraldContainerDark,
    chipUnselectedBg = DarkSurfaceVariant,
    systemBubbleBg = Color(0xFF182229),
    cardElevated = DarkSurface
)

val LocalChatColors = staticCompositionLocalOf { LightChatPalette }

private val AppDarkColorScheme = darkColorScheme(
    primary = EmeraldDark,
    onPrimary = Color(0xFF061B15),
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = Color(0xFFB5F5DF),
    secondary = Color(0xFF00A884),
    onSecondary = Color.Black,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outlineVariant = DarkDivider,
    error = DangerRed
)

private val AppLightColorScheme = lightColorScheme(
    primary = EmeraldLight,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = Color(0xFF044326),
    secondary = EmeraldDeep,
    onSecondary = Color.White,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightBg,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outlineVariant = LightDivider,
    error = DangerRed
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DigitalChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isRtl: Boolean = true,
    fontScale: Float = 1f,
    bubbleThemeIndex: Int = 0,
    wallpaperIndex: Int = 0,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AppDarkColorScheme else AppLightColorScheme
    val basePalette = if (darkTheme) DarkChatPalette else LightChatPalette

    val customOutgoing = when (bubbleThemeIndex) {
        1 -> if (darkTheme) Color(0xFF1F4E79) else Color(0xFFD6E9FF)
        2 -> if (darkTheme) Color(0xFF4A2563) else Color(0xFFEDDCFF)
        3 -> if (darkTheme) Color(0xFF134E4A) else Color(0xFFCCFBF1)
        else -> basePalette.outgoingBubble
    }
    val customWallpaper = when (wallpaperIndex) {
        1 -> if (darkTheme) Color(0xFF0F172A) else Color(0xFFE6EEF8)
        2 -> if (darkTheme) Color(0xFF14121F) else Color(0xFFF3ECF8)
        3 -> if (darkTheme) Color(0xFF0A0F0D) else Color(0xFFEAF4EC)
        else -> basePalette.wallpaperBg
    }

    val palette = basePalette.copy(
        outgoingBubble = customOutgoing,
        wallpaperBg = customWallpaper
    )

    CompositionLocalProvider(LocalChatColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(isRtl = isRtl, scale = fontScale),
            shapes = AppShapes,
            content = content
        )
    }
}
