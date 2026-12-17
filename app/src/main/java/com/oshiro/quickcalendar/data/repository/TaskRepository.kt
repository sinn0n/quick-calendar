package com.oshiro.quickcalendar.data.repository

import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.TaskInstance
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TaskRepository {
    fun observeTasksInRange(startDate: LocalDate, endDate: LocalDate): Flow<Map<LocalDate, List<TaskInstance>>>
    fun observeTasksForDate(date: LocalDate): Flow<List<TaskInstance>>
    fun observeOverdueTasks(today: LocalDate): Flow<List<TaskInstance>>
    suspend fun getTasksForDateOnce(date: LocalDate): List<TaskInstance>
    suspend fun getTasksInRangeOnce(startDate: LocalDate, endDate: LocalDate): Map<LocalDate, List<TaskInstance>>
    suspend fun getTaskById(taskId: Long): Task?
    suspend fun getAllTasksOnce(): List<Task>
    suspend fun upsertTask(task: Task): Long
    suspend fun deleteTask(taskId: Long)
    suspend fun setTaskCompleted(taskId: Long, targetDate: LocalDate, completed: Boolean)
    suspend fun toggleTaskCompleted(taskId: Long, targetDate: LocalDate): Boolean
    suspend fun toggleSubtask(subtaskId: Long, isCompleted: Boolean)
    suspend fun moveTaskToDate(taskId: Long, newDate: LocalDate)
}
