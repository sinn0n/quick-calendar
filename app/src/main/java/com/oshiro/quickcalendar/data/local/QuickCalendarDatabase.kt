package com.oshiro.quickcalendar.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.oshiro.quickcalendar.data.local.dao.TaskDao
import com.oshiro.quickcalendar.data.local.entity.SubtaskEntity
import com.oshiro.quickcalendar.data.local.entity.TaskCompletionEntity
import com.oshiro.quickcalendar.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        TaskCompletionEntity::class,
        SubtaskEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class QuickCalendarDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        const val DATABASE_NAME = "quick_calendar.db"
    }
}
