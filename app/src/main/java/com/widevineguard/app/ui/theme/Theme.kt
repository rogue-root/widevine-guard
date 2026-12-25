package com.widevineguard.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SlateBg = Color(0xFF0B1120)
val SlateSurface = Color(0xFF111827)
val SlateCard = Color(0xFF1E293B)
val SlateCardAlt = Color(0xFF263348)
val SlateBorder = Color(0xFF334155)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)

val Emerald = Color(0xFF10B981)
val EmeraldLight = Color(0xFF34D399)
val EmeraldBg = Color(0xFF064E3B)

val Coral = Color(0xFFEF4444)
val CoralLight = Color(0xFFF87171)
val CoralBg = Color(0xFF7F1D1D)

val Amber = Color(0xFFF59E0B)
val AmberLight = Color(0xFFFBBF24)
val AmberBg = Color(0xFF78350F)

val Sky = Color(0xFF38BDF8)

private val AppDarkColorScheme = darkColorScheme(
    primary = Emerald,
    onPrimary = Color(0xFF022C22),
    primaryContainer = EmeraldBg,
    onPrimaryContainer = EmeraldLight,
    secondary = Sky,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = SlateCardAlt,
    onSecondaryContainer = TextPrimary,
    background = SlateBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    error = Coral,
    onError = Color.White,
    errorContainer = CoralBg,
    onErrorContainer = CoralLight
)

@Composable
fun WidevineGuardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppDarkColorScheme,
        content = content
    )
}
