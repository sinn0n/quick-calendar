package com.oshiro.quickcalendar.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oshiro.quickcalendar.domain.model.AppThemeStyle

@Immutable
data class QuickCalendarTokens(
    val style: AppThemeStyle,
    val isDark: Boolean,
    val bgColors: List<Color>,
    val auroraTop: Color?,
    val auroraBottom: Color?,
    val cardFillColors: List<Color>,
    val cardBorderColors: List<Color>,
    val cardBorderWidth: Dp,
    val cardCornerRadius: Dp,
    val heroGradient: List<Color>,
    val heroBorderColors: List<Color>?,
    val heroText: Color,
    val heroSubtext: Color,
    val heroRingTrack: Color,
    val heroRingActive: Color,
    val primaryAccent: Color,
    val primaryAccentEnd: Color,
    val onPrimaryAccent: Color,
    val secondaryAccent: Color,
    val voiceButtonBg: Color,
    val voiceButtonBorder: Color,
    val voiceButtonText: Color,
    val switcherBg: Color,
    val switcherActiveBg: Color,
    val switcherActiveText: Color,
    val switcherInactiveText: Color,
    val selectedDayGradient: List<Color>,
    val selectedDayText: Color,
    val selectedDayGlow: Color?,
    val todayRingColor: Color,
    val dotPending: Color,
    val dotCompleted: Color,
    val taskAllDayBg: Color,
    val taskTimedBg: Color,
    val taskDoneBg: Color,
    val taskBorderColor: Color,
    val taskStripeAllDay: Color?,
    val taskStripeTimed: Color?,
    val taskStripeDone: Color?,
    val timeBadgeBg: Color,
    val timeBadgeText: Color,
    val subtaskBadgeBg: Color,
    val subtaskBadgeText: Color,
    val checkboxUncheckedBorder: Color,
    val checkboxCheckedBg: Color,
    val checkboxCheckColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val sheetBackground: Color,
    val scrimColor: Color,
    val overdueBg: Color,
    val overdueBorder: Color,
    val overdueText: Color,
    val previewSwatches: List<Color>
)

fun tokensForStyle(style: AppThemeStyle): QuickCalendarTokens = when (style) {
    AppThemeStyle.BENTO_SOFT -> QuickCalendarTokens(
        style = AppThemeStyle.BENTO_SOFT,
        isDark = false,
        bgColors = listOf(Color(0xFFF3F5FA), Color(0xFFEDF0F7)),
        auroraTop = null,
        auroraBottom = null,
        cardFillColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
        cardBorderColors = listOf(Color(0xFFE3E7F2), Color(0xFFE6EAF5)),
        cardBorderWidth = 1.dp,
        cardCornerRadius = 24.dp,
        heroGradient = listOf(Color(0xFF5A5CE6), Color(0xFF7D59FA)),
        heroBorderColors = null,
        heroText = Color.White,
        heroSubtext = Color(0xDBFFFFFF),
        heroRingTrack = Color(0x45FFFFFF),
        heroRingActive = Color.White,
        primaryAccent = Color(0xFF5A5CE6),
        primaryAccentEnd = Color(0xFF765AF7),
        onPrimaryAccent = Color.White,
        secondaryAccent = Color(0xFF149E84),
        voiceButtonBg = Color(0xFFF7F8FC),
        voiceButtonBorder = Color(0xFFDDE2F0),
        voiceButtonText = Color(0xFF1A1D2B),
        switcherBg = Color(0xFFEEF1F8),
        switcherActiveBg = Color.White,
        switcherActiveText = Color(0xFF5A5CE6),
        switcherInactiveText = Color(0xFF6B7280),
        selectedDayGradient = listOf(Color(0xFF5A5CE6), Color(0xFF7D59FA)),
        selectedDayText = Color.White,
        selectedDayGlow = null,
        todayRingColor = Color(0xFF5A5CE6),
        dotPending = Color(0xFFF06482),
        dotCompleted = Color(0xFF149E84),
        taskAllDayBg = Color(0xFFEAF7F3),
        taskTimedBg = Color(0xFFEEF0FD),
        taskDoneBg = Color(0xFFF3F4F8),
        taskBorderColor = Color(0xFFDCE3F0),
        taskStripeAllDay = null,
        taskStripeTimed = null,
        taskStripeDone = null,
        timeBadgeBg = Color(0xFFDCE0FC),
        timeBadgeText = Color(0xFF4244B8),
        subtaskBadgeBg = Color(0xFFD1EFE5),
        subtaskBadgeText = Color(0xFF0E7662),
        checkboxUncheckedBorder = Color(0xFF9EA6BA),
        checkboxCheckedBg = Color(0xFF5A5CE6),
        checkboxCheckColor = Color.White,
        textPrimary = Color(0xFF151826),
        textSecondary = Color(0xFF5C6478),
        textMuted = Color(0xFFA0A7B8),
        sheetBackground = Color(0xFFFFFFFF),
        scrimColor = Color(0x66121524),
        overdueBg = Color(0xFFFFF0EE),
        overdueBorder = Color(0xFFFFCBC3),
        overdueText = Color(0xFFB42318),
        previewSwatches = listOf(Color(0xFFF2F4FA), Color(0xFF5A5CE6), Color(0xFF149E84))
    )

    AppThemeStyle.LIQUID_GLASS -> QuickCalendarTokens(
        style = AppThemeStyle.LIQUID_GLASS,
        isDark = true,
        bgColors = listOf(Color(0xFF070E10), Color(0xFF0C1F24), Color(0xFF081519)),
        auroraTop = Color(0x5C289680),
        auroraBottom = Color(0x4A1A6E75),
        cardFillColors = listOf(Color(0x26FFFFFF), Color(0x14FFFFFF), Color(0x1C142B30)),
        cardBorderColors = listOf(Color(0x4DFFFFFF), Color(0x1AFFFFFF), Color(0x33FFFFFF)),
        cardBorderWidth = 1.dp,
        cardCornerRadius = 24.dp,
        heroGradient = listOf(Color(0x42258E7A), Color(0x2A142E33)),
        heroBorderColors = listOf(Color(0x55FFFFFF), Color(0x22FFFFFF)),
        heroText = Color(0xF5FFFFFF),
        heroSubtext = Color(0xB8FFFFFF),
        heroRingTrack = Color(0x33FFFFFF),
        heroRingActive = Color(0xFF56E2C4),
        primaryAccent = Color(0xFFF05434),
        primaryAccentEnd = Color(0xFFFF6D4D),
        onPrimaryAccent = Color.White,
        secondaryAccent = Color(0xFF56E2C4),
        voiceButtonBg = Color(0x22FFFFFF),
        voiceButtonBorder = Color(0x44FFFFFF),
        voiceButtonText = Color(0xF5FFFFFF),
        switcherBg = Color(0x1CFFFFFF),
        switcherActiveBg = Color(0x38FFFFFF),
        switcherActiveText = Color.White,
        switcherInactiveText = Color(0xA6FFFFFF),
        selectedDayGradient = listOf(Color(0xFFFF6D4D), Color(0xFFF05434)),
        selectedDayText = Color.White,
        selectedDayGlow = Color(0x66F05434),
        todayRingColor = Color(0xFFFF6D4D),
        dotPending = Color(0xFFFF6D4D),
        dotCompleted = Color(0xFF56E2C4),
        taskAllDayBg = Color(0x20FFFFFF),
        taskTimedBg = Color(0x22FFFFFF),
        taskDoneBg = Color(0x14FFFFFF),
        taskBorderColor = Color(0x36FFFFFF),
        taskStripeAllDay = null,
        taskStripeTimed = null,
        taskStripeDone = null,
        timeBadgeBg = Color(0x33F05434),
        timeBadgeText = Color(0xFFFFC5B8),
        subtaskBadgeBg = Color(0x2B56E2C4),
        subtaskBadgeText = Color(0xFFB5FFF0),
        checkboxUncheckedBorder = Color(0x88FFFFFF),
        checkboxCheckedBg = Color(0xFFF05434),
        checkboxCheckColor = Color.White,
        textPrimary = Color(0xF5FFFFFF),
        textSecondary = Color(0xB3FFFFFF),
        textMuted = Color(0x66FFFFFF),
        sheetBackground = Color(0xFF0E1D21),
        scrimColor = Color(0xAA040A0C),
        overdueBg = Color(0x38F05434),
        overdueBorder = Color(0x66FF785A),
        overdueText = Color(0xFFFFDAD2),
        previewSwatches = listOf(Color(0xFF0C1F24), Color(0xFFF05434), Color(0xFF56E2C4))
    )

    AppThemeStyle.EDITORIAL -> QuickCalendarTokens(
        style = AppThemeStyle.EDITORIAL,
        isDark = false,
        bgColors = listOf(Color(0xFFF7F6F2), Color(0xFFF4F2EC)),
        auroraTop = null,
        auroraBottom = null,
        cardFillColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
        cardBorderColors = listOf(Color(0xFFDAD6CC), Color(0xFFDAD6CC)),
        cardBorderWidth = 1.dp,
        cardCornerRadius = 18.dp,
        heroGradient = listOf(Color(0xFF151517), Color(0xFF232327)),
        heroBorderColors = null,
        heroText = Color(0xFFFAF9F5),
        heroSubtext = Color(0xB8FAF9F5),
        heroRingTrack = Color(0x38FFFFFF),
        heroRingActive = Color(0xFFFF4D2E),
        primaryAccent = Color(0xFF141416),
        primaryAccentEnd = Color(0xFF26262A),
        onPrimaryAccent = Color.White,
        secondaryAccent = Color(0xFFFF4D2E),
        voiceButtonBg = Color(0xFFF5F4EF),
        voiceButtonBorder = Color(0xFFD1CCC0),
        voiceButtonText = Color(0xFF141416),
        switcherBg = Color(0xFFEBE8E0),
        switcherActiveBg = Color(0xFF141416),
        switcherActiveText = Color.White,
        switcherInactiveText = Color(0xFF5E5B53),
        selectedDayGradient = listOf(Color(0xFF141416), Color(0xFF141416)),
        selectedDayText = Color.White,
        selectedDayGlow = null,
        todayRingColor = Color(0xFFFF4D2E),
        dotPending = Color(0xFFFF4D2E),
        dotCompleted = Color(0xFF141416),
        taskAllDayBg = Color(0xFFFFFFFF),
        taskTimedBg = Color(0xFFFFFFFF),
        taskDoneBg = Color(0xFFF5F4EF),
        taskBorderColor = Color(0xFFDAD6CC),
        taskStripeAllDay = Color(0xFF141416),
        taskStripeTimed = Color(0xFFFF4D2E),
        taskStripeDone = Color(0xFFB7B2A6),
        timeBadgeBg = Color(0xFFFFEFEA),
        timeBadgeText = Color(0xFFD6361A),
        subtaskBadgeBg = Color(0xFFEFEDE6),
        subtaskBadgeText = Color(0xFF2C2A26),
        checkboxUncheckedBorder = Color(0xFF8C887E),
        checkboxCheckedBg = Color(0xFF141416),
        checkboxCheckColor = Color.White,
        textPrimary = Color(0xFF141416),
        textSecondary = Color(0xFF5F5B53),
        textMuted = Color(0xFFA29D92),
        sheetBackground = Color(0xFFFAF9F5),
        scrimColor = Color(0x70141416),
        overdueBg = Color(0xFFFFF1ED),
        overdueBorder = Color(0xFFFFC1B3),
        overdueText = Color(0xFFB82A11),
        previewSwatches = listOf(Color(0xFFF7F6F2), Color(0xFF141416), Color(0xFFFF4D2E))
    )

    AppThemeStyle.AURORA_OLED -> QuickCalendarTokens(
        style = AppThemeStyle.AURORA_OLED,
        isDark = true,
        bgColors = listOf(Color(0xFF080A12), Color(0xFF0A0D17), Color(0xFF070910)),
        auroraTop = Color(0x5A6366F1),
        auroraBottom = Color(0x4506B6D4),
        cardFillColors = listOf(Color(0xFF151928), Color(0xFF111421)),
        cardBorderColors = listOf(Color(0x40818CF8), Color(0x2822D3EE)),
        cardBorderWidth = 1.dp,
        cardCornerRadius = 22.dp,
        heroGradient = listOf(Color(0xFF5B5DF0), Color(0xFF0EA5E9)),
        heroBorderColors = listOf(Color(0x6638BDF8), Color(0x33818CF8)),
        heroText = Color.White,
        heroSubtext = Color(0xDCFFFFFF),
        heroRingTrack = Color(0x40FFFFFF),
        heroRingActive = Color(0xFF67E8F9),
        primaryAccent = Color(0xFF6366F1),
        primaryAccentEnd = Color(0xFF06B6D4),
        onPrimaryAccent = Color.White,
        secondaryAccent = Color(0xFF34D399),
        voiceButtonBg = Color(0xFF1B2033),
        voiceButtonBorder = Color(0x44818CF8),
        voiceButtonText = Color(0xFFF3F6FF),
        switcherBg = Color(0xFF1C2135),
        switcherActiveBg = Color(0xFF2D3554),
        switcherActiveText = Color(0xFF67E8F9),
        switcherInactiveText = Color(0xFF8E96B0),
        selectedDayGradient = listOf(Color(0xFF6366F1), Color(0xFF22D3EE)),
        selectedDayText = Color.White,
        selectedDayGlow = Color(0x6622D3EE),
        todayRingColor = Color(0xFF22D3EE),
        dotPending = Color(0xFF22D3EE),
        dotCompleted = Color(0xFF34D399),
        taskAllDayBg = Color(0xFF151A2A),
        taskTimedBg = Color(0xFF171C2F),
        taskDoneBg = Color(0xFF101320),
        taskBorderColor = Color(0x30818CF8),
        taskStripeAllDay = null,
        taskStripeTimed = null,
        taskStripeDone = null,
        timeBadgeBg = Color(0xFF5B45D6),
        timeBadgeText = Color.White,
        subtaskBadgeBg = Color(0xFF133A4B),
        subtaskBadgeText = Color(0xFF67E8F9),
        checkboxUncheckedBorder = Color(0xFF636D8E),
        checkboxCheckedBg = Color(0xFF34D399),
        checkboxCheckColor = Color(0xFF052419),
        textPrimary = Color(0xFFF4F6FF),
        textSecondary = Color(0xFFA0A8C4),
        textMuted = Color(0xFF5E6680),
        sheetBackground = Color(0xFF111523),
        scrimColor = Color(0xB804060B),
        overdueBg = Color(0x38EF4444),
        overdueBorder = Color(0x66F87171),
        overdueText = Color(0xFFFECACA),
        previewSwatches = listOf(Color(0xFF0A0D17), Color(0xFF6366F1), Color(0xFF22D3EE))
    )
}

val LocalQuickCalendarTokens = staticCompositionLocalOf { tokensForStyle(AppThemeStyle.BENTO_SOFT) }

@Composable
fun ThemedBackdrop(
    tokens: QuickCalendarTokens = LocalQuickCalendarTokens.current,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(tokens.bgColors))
    ) {
        if (tokens.auroraTop != null || tokens.auroraBottom != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                tokens.auroraTop?.let { topGlow ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(topGlow, topGlow.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.52f, size.height * 0.24f),
                            radius = size.width * 0.85f
                        ),
                        radius = size.width * 0.85f,
                        center = Offset(size.width * 0.52f, size.height * 0.24f)
                    )
                }
                tokens.auroraBottom?.let { bottomGlow ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(bottomGlow, bottomGlow.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(size.width * 0.80f, size.height * 0.80f),
                            radius = size.width * 0.78f
                        ),
                        radius = size.width * 0.78f,
                        center = Offset(size.width * 0.80f, size.height * 0.80f)
                    )
                }
            }
        }
        content()
    }
}

fun Modifier.bentoCardSurface(
    tokens: QuickCalendarTokens,
    shape: Shape = RoundedCornerShape(tokens.cardCornerRadius)
): Modifier = this
    .clip(shape)
    .background(Brush.linearGradient(tokens.cardFillColors), shape)
    .border(tokens.cardBorderWidth, Brush.linearGradient(tokens.cardBorderColors), shape)
