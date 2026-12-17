package com.oshiro.quickcalendar.di

import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.ports.WidgetRefresher
import com.oshiro.quickcalendar.notification.TaskAlarmScheduler
import com.oshiro.quickcalendar.widget.GlanceWidgetRefresher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PortBindingsModule {

    @Binds
    @Singleton
    abstract fun bindTaskAlarmController(impl: TaskAlarmScheduler): TaskAlarmController

    @Binds
    @Singleton
    abstract fun bindWidgetRefresher(impl: GlanceWidgetRefresher): WidgetRefresher
}
