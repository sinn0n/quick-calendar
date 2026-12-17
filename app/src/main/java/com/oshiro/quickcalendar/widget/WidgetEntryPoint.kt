package com.oshiro.quickcalendar.widget

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.oshiro.quickcalendar.data.repository.SettingsRepository
import com.oshiro.quickcalendar.data.repository.TaskRepository
import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.ports.WidgetRefresher
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun taskRepository(): TaskRepository
    fun settingsRepository(): SettingsRepository
    fun alarmController(): TaskAlarmController
    fun widgetRefresher(): WidgetRefresher
}

fun Context.widgetEntryPoint(): WidgetEntryPoint =
    EntryPointAccessors.fromApplication(applicationContext, WidgetEntryPoint::class.java)

internal val WIDGET_REFRESH_NONCE = longPreferencesKey("widget_refresh_nonce")

@Singleton
class GlanceWidgetRefresher @Inject constructor(
    @ApplicationContext private val context: Context
) : WidgetRefresher {

    override suspend fun refreshAll() {
        val nonce = System.nanoTime()
        refreshWidgetType(TodayTasksWidget(), TodayTasksWidget::class.java, nonce)
        refreshWidgetType(CompactCalendarWidget(), CompactCalendarWidget::class.java, nonce)
        refreshWidgetType(QuickAddWidget(), QuickAddWidget::class.java, nonce)
    }

    private suspend fun <T : GlanceAppWidget> refreshWidgetType(
        widget: T,
        clazz: Class<T>,
        nonce: Long
    ) {
        runCatching {
            val manager = GlanceAppWidgetManager(context)
            val ids = manager.getGlanceIds(clazz)
            for (id in ids) {
                updateAppWidgetState(context, PreferencesGlanceStateDefinition, id) { prefs ->
                    prefs.toMutablePreferences().apply {
                        this[WIDGET_REFRESH_NONCE] = nonce
                    }
                }
                widget.update(context, id)
            }
        }
    }
}
