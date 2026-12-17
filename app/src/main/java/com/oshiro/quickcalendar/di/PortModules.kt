package com.oshiro.quickcalendar.di

import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.ports.WidgetRefresher
import com.oshiro.quickcalendar.notification.TaskAlarmScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AlarmBindingsModule {

    @Binds
    @Singleton
    abstract fun bindTaskAlarmController(impl: TaskAlarmScheduler): TaskAlarmController
}

@Module
@InstallIn(SingletonComponent::class)
object WidgetPlaceholderModule {

    @Provides
    @Singleton
    fun provideWidgetRefresher(): WidgetRefresher = object : WidgetRefresher {
        override suspend fun refreshAll() = Unit
    }
}
