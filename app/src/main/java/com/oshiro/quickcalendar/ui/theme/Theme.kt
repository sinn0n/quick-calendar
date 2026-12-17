package com.oshiro.quickcalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.oshiro.quickcalendar.domain.model.AppThemeStyle

private val QuickCalendarTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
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
        fontWeight = FontWeight.SemiBold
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
    themeStyle: AppThemeStyle = AppThemeStyle.BENTO_SOFT,
    content: @Composable () -> Unit
) {
    val tokens = remember(themeStyle) { tokensForStyle(themeStyle) }

    val colorScheme = remember(tokens) {
        if (tokens.isDark) {
            darkColorScheme(
                primary = tokens.primaryAccent,
                onPrimary = tokens.onPrimaryAccent,
                primaryContainer = tokens.primaryAccent.copy(alpha = 0.28f),
                onPrimaryContainer = Color.White,
                secondary = tokens.secondaryAccent,
                onSecondary = Color.Black,
                secondaryContainer = tokens.secondaryAccent.copy(alpha = 0.22f),
                onSecondaryContainer = Color.White,
                background = tokens.bgColors.first(),
                onBackground = tokens.textPrimary,
                surface = tokens.sheetBackground,
                onSurface = tokens.textPrimary,
                surfaceVariant = tokens.switcherBg,
                onSurfaceVariant = tokens.textSecondary,
                surfaceContainerLow = tokens.cardFillColors.first(),
                surfaceContainer = tokens.cardFillColors.last(),
                surfaceContainerHigh = tokens.sheetBackground,
                outline = tokens.cardBorderColors.first(),
                outlineVariant = tokens.taskBorderColor,
                error = Color(0xFFFF6B57),
                onError = Color.White,
                errorContainer = tokens.overdueBg,
                onErrorContainer = tokens.overdueText
            )
        } else {
            lightColorScheme(
                primary = tokens.primaryAccent,
                onPrimary = tokens.onPrimaryAccent,
                primaryContainer = tokens.primaryAccent.copy(alpha = 0.14f),
                onPrimaryContainer = tokens.primaryAccent,
                secondary = tokens.secondaryAccent,
                onSecondary = Color.White,
                secondaryContainer = tokens.secondaryAccent.copy(alpha = 0.14f),
                onSecondaryContainer = tokens.secondaryAccent,
                background = tokens.bgColors.first(),
                onBackground = tokens.textPrimary,
                surface = tokens.sheetBackground,
                onSurface = tokens.textPrimary,
                surfaceVariant = tokens.switcherBg,
                onSurfaceVariant = tokens.textSecondary,
                surfaceContainerLow = tokens.cardFillColors.first(),
                surfaceContainer = tokens.cardFillColors.first(),
                surfaceContainerHigh = tokens.sheetBackground,
                outline = tokens.cardBorderColors.first(),
                outlineVariant = tokens.taskBorderColor,
                error = Color(0xFFD92D20),
                onError = Color.White,
                errorContainer = tokens.overdueBg,
                onErrorContainer = tokens.overdueText
            )
        }
    }

    CompositionLocalProvider(LocalQuickCalendarTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QuickCalendarTypography,
            content = content
        )
    }
}
