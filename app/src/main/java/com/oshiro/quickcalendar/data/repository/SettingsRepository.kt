package com.oshiro.quickcalendar.data.repository

import com.oshiro.quickcalendar.domain.model.AppLanguage
import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.AppThemeStyle
import com.oshiro.quickcalendar.domain.model.WidgetStyle
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek

interface SettingsRepository {
    val settingsFlow: Flow<AppSettings>
    suspend fun getSettingsOnce(): AppSettings
    suspend fun setDailySummaryEnabled(enabled: Boolean)
    suspend fun setDailySummaryTime(hour: Int, minute: Int)
    suspend fun setFirstDayOfWeek(dayOfWeek: DayOfWeek)
    suspend fun setDefaultReminderMinutes(minutes: Int?)
    suspend fun setAppLanguage(language: AppLanguage)
    suspend fun setThemeStyle(style: AppThemeStyle)
    suspend fun setWidgetStyle(style: WidgetStyle)
}
