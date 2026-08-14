package com.moons.dream.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Midnight = Color(0xFF070B20)
val DeepIndigo = Color(0xFF10183B)
val MoonSilver = Color(0xFFE9E7FF)
val MoonGlow = Color(0xFFC8C5FF)
val Lavender = Color(0xFFAAA2E8)
val Mist = Color(0xFFB9BBD3)
val Glass = Color(0xFF171D42)
val GlassLight = Color(0xFF222955)

private val MoonlightColors = darkColorScheme(
    primary = MoonGlow,
    onPrimary = Color(0xFF15112E),
    primaryContainer = Color(0xFF302C63),
    onPrimaryContainer = MoonSilver,
    secondary = Lavender,
    onSecondary = Color(0xFF17132D),
    secondaryContainer = Color(0xFF292650),
    onSecondaryContainer = MoonSilver,
    background = Midnight,
    onBackground = MoonSilver,
    surface = Glass,
    onSurface = MoonSilver,
    surfaceVariant = GlassLight,
    onSurfaceVariant = Mist,
    outline = Color(0xFF64698D),
    outlineVariant = Color(0xFF343A61),
    error = Color(0xFFFFB4AB),
)

private val MoonlightTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = 0.2.sp,
        color = MoonSilver,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = MoonSilver,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = MoonSilver,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 25.sp,
        color = MoonSilver,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 23.sp,
        color = Mist,
    ),
)

@Composable
fun MoonsDreamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MoonlightColors,
        typography = MoonlightTypography,
    ) {
        CompositionLocalProvider(LocalContentColor provides MoonlightColors.onSurface) {
            content()
        }
    }
}
