package com.oshiro.quickcalendar.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object LiquidGlassPalette {
    val DeepObsidian = Color(0xFF070E10)
    val DeepEmerald = Color(0xFF0C1F24)
    val DeepTealBottom = Color(0xFF09171B)
    val SheetBackground = Color(0xFF0E1D21)

    val AuroraEmerald = Color(0xFF289680)
    val AuroraTeal = Color(0xFF1A6E75)

    val CoralAccent = Color(0xFFF05434)
    val CoralBright = Color(0xFFFF6D4D)
    val CoralGlow = Color(0x66F05434)

    val MintAccent = Color(0xFF56E2C4)

    val GlassFillTop = Color(0x28FFFFFF)
    val GlassFillMid = Color(0x14FFFFFF)
    val GlassFillBottom = Color(0x1C142B30)

    val GlassCardFillTop = Color(0x22FFFFFF)
    val GlassCardFillBottom = Color(0x1219343A)

    val GlassBorderStart = Color(0x4DFFFFFF)
    val GlassBorderMid = Color(0x18FFFFFF)
    val GlassBorderEnd = Color(0x30FFFFFF)

    val TextPrimary = Color(0xF5FFFFFF)
    val TextSecondary = Color(0xB3FFFFFF)
    val TextMuted = Color(0x66FFFFFF)
}

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LiquidGlassPalette.DeepObsidian,
                        LiquidGlassPalette.DeepEmerald,
                        LiquidGlassPalette.DeepTealBottom
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft upper-center emerald aurora glow behind the calendar card
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiquidGlassPalette.AuroraEmerald.copy(alpha = 0.36f),
                        LiquidGlassPalette.AuroraTeal.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.54f, size.height * 0.28f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.54f, size.height * 0.28f)
            )
            // Soft lower-right ambient teal glow behind task cards & floating dock
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiquidGlassPalette.AuroraTeal.copy(alpha = 0.30f),
                        LiquidGlassPalette.AuroraEmerald.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.82f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.78f, size.height * 0.82f)
            )
            // Subtle upper-left specular mist
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x1A6CE8D0),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.12f, size.height * 0.08f)
            )
        }
        content()
    }
}

fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.dp,
    elevated: Boolean = false,
    tintColor: Color? = null
): Modifier {
    val fillBrush = if (tintColor != null) {
        Brush.linearGradient(
            colors = listOf(
                tintColor.copy(alpha = 0.28f),
                tintColor.copy(alpha = 0.14f)
            )
        )
    } else if (elevated) {
        Brush.linearGradient(
            colors = listOf(
                LiquidGlassPalette.GlassFillTop,
                LiquidGlassPalette.GlassFillMid,
                LiquidGlassPalette.GlassFillBottom
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                LiquidGlassPalette.GlassCardFillTop,
                LiquidGlassPalette.GlassCardFillBottom
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            LiquidGlassPalette.GlassBorderStart,
            LiquidGlassPalette.GlassBorderMid,
            LiquidGlassPalette.GlassBorderEnd
        )
    )

    return this
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .border(width = borderWidth, brush = borderBrush, shape = shape)
}
