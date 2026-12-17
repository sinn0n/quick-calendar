package com.oshiro.quickcalendar.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.AppThemeStyle

@Composable
fun ThemeStyleGrid(
    selectedStyle: AppThemeStyle,
    onSelectStyle: (AppThemeStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTokens = LocalQuickCalendarTokens.current
    val items = listOf(
        Triple(AppThemeStyle.BENTO_SOFT, R.string.theme_bento_soft, R.string.theme_bento_soft_desc),
        Triple(AppThemeStyle.LIQUID_GLASS, R.string.theme_liquid_glass, R.string.theme_liquid_glass_desc),
        Triple(AppThemeStyle.EDITORIAL, R.string.theme_editorial, R.string.theme_editorial_desc),
        Triple(AppThemeStyle.AURORA_OLED, R.string.theme_aurora_oled, R.string.theme_aurora_oled_desc)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { (style, titleRes, descRes) ->
                    val previewTokens = tokensForStyle(style)
                    val isSelected = style == selectedStyle
                    val shape = RoundedCornerShape(18.dp)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(Brush.linearGradient(previewTokens.bgColors))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) activeTokens.primaryAccent else previewTokens.cardBorderColors.first(),
                                shape = shape
                            )
                            .clickable { onSelectStyle(style) }
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                previewTokens.previewSwatches.forEach { swatch ->
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(0.75.dp, previewTokens.cardBorderColors.first(), CircleShape)
                                    )
                                }
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(activeTokens.primaryAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = activeTokens.onPrimaryAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(titleRes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = previewTokens.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(descRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = previewTokens.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerBottomSheet(
    selectedStyle: AppThemeStyle,
    onSelectStyle: (AppThemeStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalQuickCalendarTokens.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = tokens.sheetBackground,
        contentColor = tokens.textPrimary,
        scrimColor = tokens.scrimColor,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_theme_title),
                style = MaterialTheme.typography.titleLarge,
                color = tokens.textPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            ThemeStyleGrid(
                selectedStyle = selectedStyle,
                onSelectStyle = { style ->
                    onSelectStyle(style)
                    onDismiss()
                }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
