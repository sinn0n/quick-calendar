package com.oshiro.quickcalendar.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.oshiro.quickcalendar.MainActivity
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.VoiceCaptureActivity
import com.oshiro.quickcalendar.domain.model.WidgetStyle

class QuickAddWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetStyle = runCatching {
            context.widgetEntryPoint().settingsRepository().getSettingsOnce().widgetStyle
        }.getOrDefault(WidgetStyle.LIQUID_GLASS)

        provideContent {
            currentState<Preferences>()[WIDGET_REFRESH_NONCE]
            QuickAddWidgetContent(context, widgetVisualSpecFor(widgetStyle))
        }
    }
}

@Composable
private fun QuickAddWidgetContent(context: Context, spec: WidgetVisualSpec) {
    val addIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_ADD_TASK
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val voiceIntent = Intent(context, VoiceCaptureActivity::class.java).apply {
        action = VoiceCaptureActivity.ACTION_VOICE_CAPTURE
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(spec.backgroundRes))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight()
                .background(ImageProvider(spec.itemBackgroundRes))
                .clickable(actionStartActivity(addIntent)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(spec.addIconRes),
                contentDescription = context.getString(R.string.add_task),
                modifier = GlanceModifier.size(18.dp)
            )
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight()
                .background(ImageProvider(spec.itemBackgroundRes))
                .clickable(actionStartActivity(voiceIntent)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(spec.micIconRes),
                contentDescription = context.getString(R.string.voice_input),
                modifier = GlanceModifier.size(16.dp)
            )
        }
    }
}

class QuickAddWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickAddWidget()
}
