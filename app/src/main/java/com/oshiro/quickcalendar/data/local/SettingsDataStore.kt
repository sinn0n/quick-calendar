package com.oshiro.quickcalendar.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.oshiro.quickcalendar.data.repository.SettingsRepository
import com.oshiro.quickcalendar.domain.model.AppLanguage
import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.AppThemeStyle
import com.oshiro.quickcalendar.domain.model.WidgetStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "quick_calendar_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {
    private object Keys {
        val DAILY_SUMMARY_ENABLED = booleanPreferencesKey("daily_summary_enabled")
        val DAILY_SUMMARY_HOUR = intPreferencesKey("daily_summary_hour")
        val DAILY_SUMMARY_MINUTE = intPreferencesKey("daily_summary_minute")
        val FIRST_DAY_OF_WEEK = intPreferencesKey("first_day_of_week")
        val DEFAULT_REMINDER_MINUTES = intPreferencesKey("default_reminder_minutes")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val WIDGET_STYLE = stringPreferencesKey("widget_style")
    }

    override val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val rawReminder = prefs[Keys.DEFAULT_REMINDER_MINUTES]
        AppSettings(
            dailySummaryEnabled = prefs[Keys.DAILY_SUMMARY_ENABLED] ?: true,
            dailySummaryHour = prefs[Keys.DAILY_SUMMARY_HOUR] ?: 8,
            dailySummaryMinute = prefs[Keys.DAILY_SUMMARY_MINUTE] ?: 30,
            firstDayOfWeek = prefs[Keys.FIRST_DAY_OF_WEEK]?.let { DayOfWeek.of(it.coerceIn(1, 7)) }
                ?: DayOfWeek.MONDAY,
            defaultReminderMinutes = when {
                rawReminder == null -> 15
                rawReminder < 0 -> null
                else -> rawReminder
            },
            appLanguage = AppLanguage.fromTag(prefs[Keys.APP_LANGUAGE]),
            themeStyle = AppThemeStyle.fromName(prefs[Keys.THEME_STYLE]),
            widgetStyle = WidgetStyle.fromName(prefs[Keys.WIDGET_STYLE])
        )
    }

    override suspend fun getSettingsOnce(): AppSettings = settingsFlow.first()

    override suspend fun setDailySummaryEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DAILY_SUMMARY_ENABLED] = enabled }
    }

    override suspend fun setDailySummaryTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit {
            it[Keys.DAILY_SUMMARY_HOUR] = hour.coerceIn(0, 23)
            it[Keys.DAILY_SUMMARY_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    override suspend fun setFirstDayOfWeek(dayOfWeek: DayOfWeek) {
        context.settingsDataStore.edit { it[Keys.FIRST_DAY_OF_WEEK] = dayOfWeek.value }
    }

    override suspend fun setDefaultReminderMinutes(minutes: Int?) {
        context.settingsDataStore.edit {
            it[Keys.DEFAULT_REMINDER_MINUTES] = minutes ?: -1
        }
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.APP_LANGUAGE] = language.tag }
    }

    override suspend fun setThemeStyle(style: AppThemeStyle) {
        context.settingsDataStore.edit { it[Keys.THEME_STYLE] = style.name }
    }

    override suspend fun setWidgetStyle(style: WidgetStyle) {
        context.settingsDataStore.edit { it[Keys.WIDGET_STYLE] = style.name }
    }
}
