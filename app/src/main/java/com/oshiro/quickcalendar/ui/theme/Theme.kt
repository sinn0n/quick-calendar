package com.oshiro.quickcalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LiquidGlassDarkColorScheme = darkColorScheme(
    primary = LiquidGlassPalette.CoralAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0x44F05434),
    onPrimaryContainer = Color(0xFFFFDAD2),
    secondary = LiquidGlassPalette.MintAccent,
    onSecondary = Color(0xFF042620),
    secondaryContainer = Color(0x3056E2C4),
    onSecondaryContainer = Color(0xFFD6FFF4),
    tertiary = Color(0xFF7AD9F5),
    onTertiary = Color(0xFF042430),
    background = LiquidGlassPalette.DeepObsidian,
    onBackground = LiquidGlassPalette.TextPrimary,
    surface = LiquidGlassPalette.SheetBackground,
    onSurface = LiquidGlassPalette.TextPrimary,
    surfaceVariant = Color(0x28FFFFFF),
    onSurfaceVariant = LiquidGlassPalette.TextSecondary,
    surfaceContainerLow = Color(0x1EFFFFFF),
    surfaceContainer = Color(0x26FFFFFF),
    surfaceContainerHigh = Color(0xFF13262B),
    outline = Color(0x3DFFFFFF),
    outlineVariant = Color(0x22FFFFFF),
    error = Color(0xFFFF6B57),
    onError = Color.White,
    errorContainer = Color(0x38FF5B45),
    onErrorContainer = Color(0xFFFFDCD6)
)

private val QuickCalendarTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun QuickCalendarTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LiquidGlassDarkColorScheme,
        typography = QuickCalendarTypography,
        content = content
    )
}
