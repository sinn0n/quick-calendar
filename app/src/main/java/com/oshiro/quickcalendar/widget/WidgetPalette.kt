package com.oshiro.quickcalendar.widget

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.WidgetStyle

data class WidgetVisualSpec(
    @DrawableRes val backgroundRes: Int,
    @DrawableRes val itemBackgroundRes: Int,
    @DrawableRes val circleButtonRes: Int,
    @DrawableRes val todayCircleRes: Int,
    @DrawableRes val addIconRes: Int,
    @DrawableRes val micIconRes: Int,
    val textPrimary: ColorProvider,
    val textSecondary: ColorProvider,
    val textDim: ColorProvider,
    val todayText: ColorProvider,
    val accentDot: ColorProvider,
    val checkedAccent: ColorProvider
)

fun widgetVisualSpecFor(style: WidgetStyle): WidgetVisualSpec = when (style) {
    WidgetStyle.LIQUID_GLASS -> WidgetVisualSpec(
        backgroundRes = R.drawable.widget_liquid_glass_bg,
        itemBackgroundRes = R.drawable.widget_glass_item_bg,
        circleButtonRes = R.drawable.widget_glass_circle_btn,
        todayCircleRes = R.drawable.widget_today_circle,
        addIconRes = R.drawable.ic_widget_add_white,
        micIconRes = R.drawable.ic_widget_mic_white,
        textPrimary = ColorProvider(Color(0xF5FFFFFF)),
        textSecondary = ColorProvider(Color(0xCCFFFFFF)),
        textDim = ColorProvider(Color(0x6EFFFFFF)),
        todayText = ColorProvider(Color.White),
        accentDot = ColorProvider(Color(0xFFFF7A5C)),
        checkedAccent = ColorProvider(Color(0xFF56E2C4))
    )

    WidgetStyle.BENTO_SOFT -> WidgetVisualSpec(
        backgroundRes = R.drawable.widget_bento_soft_bg,
        itemBackgroundRes = R.drawable.widget_light_item_bg,
        circleButtonRes = R.drawable.widget_light_circle_btn,
        todayCircleRes = R.drawable.widget_today_circle_indigo,
        addIconRes = R.drawable.ic_widget_add_dark,
        micIconRes = R.drawable.ic_widget_mic_dark,
        textPrimary = ColorProvider(Color(0xFF161926)),
        textSecondary = ColorProvider(Color(0xFF5E667A)),
        textDim = ColorProvider(Color(0xFFA3ABC0)),
        todayText = ColorProvider(Color.White),
        accentDot = ColorProvider(Color(0xFF5A5CE6)),
        checkedAccent = ColorProvider(Color(0xFF149E84))
    )

    WidgetStyle.LIQUID_DARK -> WidgetVisualSpec(
        backgroundRes = R.drawable.widget_liquid_dark_bg,
        itemBackgroundRes = R.drawable.widget_glass_item_bg,
        circleButtonRes = R.drawable.widget_glass_circle_btn,
        todayCircleRes = R.drawable.widget_today_circle,
        addIconRes = R.drawable.ic_widget_add_white,
        micIconRes = R.drawable.ic_widget_mic_white,
        textPrimary = ColorProvider(Color(0xF5FFFFFF)),
        textSecondary = ColorProvider(Color(0xB8FFFFFF)),
        textDim = ColorProvider(Color(0x66FFFFFF)),
        todayText = ColorProvider(Color.White),
        accentDot = ColorProvider(Color(0xFFFF6D4D)),
        checkedAccent = ColorProvider(Color(0xFF56E2C4))
    )

    WidgetStyle.EDITORIAL -> WidgetVisualSpec(
        backgroundRes = R.drawable.widget_editorial_bg,
        itemBackgroundRes = R.drawable.widget_light_item_bg,
        circleButtonRes = R.drawable.widget_light_circle_btn,
        todayCircleRes = R.drawable.widget_today_circle_black,
        addIconRes = R.drawable.ic_widget_add_dark,
        micIconRes = R.drawable.ic_widget_mic_dark,
        textPrimary = ColorProvider(Color(0xFF141416)),
        textSecondary = ColorProvider(Color(0xFF615D54)),
        textDim = ColorProvider(Color(0xFFA8A397)),
        todayText = ColorProvider(Color.White),
        accentDot = ColorProvider(Color(0xFFFF4D2E)),
        checkedAccent = ColorProvider(Color(0xFFFF4D2E))
    )

    WidgetStyle.AURORA_OLED -> WidgetVisualSpec(
        backgroundRes = R.drawable.widget_aurora_oled_bg,
        itemBackgroundRes = R.drawable.widget_glass_item_bg,
        circleButtonRes = R.drawable.widget_glass_circle_btn,
        todayCircleRes = R.drawable.widget_today_circle_aurora,
        addIconRes = R.drawable.ic_widget_add_white,
        micIconRes = R.drawable.ic_widget_mic_white,
        textPrimary = ColorProvider(Color(0xFFF4F6FF)),
        textSecondary = ColorProvider(Color(0xFFA4ACC8)),
        textDim = ColorProvider(Color(0xFF606885)),
        todayText = ColorProvider(Color.White),
        accentDot = ColorProvider(Color(0xFF22D3EE)),
        checkedAccent = ColorProvider(Color(0xFF34D399))
    )
}
