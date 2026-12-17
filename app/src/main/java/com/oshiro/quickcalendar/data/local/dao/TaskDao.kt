package com.oshiro.quickcalendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.oshiro.quickcalendar.data.local.entity.SubtaskEntity
import com.oshiro.quickcalendar.data.local.entity.TaskCompletionEntity
import com.oshiro.quickcalendar.data.local.entity.TaskEntity
import com.oshiro.quickcalendar.data.local.entity.TaskWithSubtasks
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Transaction
    @Query("SELECT * FROM tasks ORDER BY dateEpochDay ASC, startTimeMinutes ASC, id ASC")
    fun observeAllTasksWithSubtasks(): Flow<List<TaskWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM tasks ORDER BY dateEpochDay ASC, startTimeMinutes ASC, id ASC")
    suspend fun getAllTasksWithSubtasksOnce(): List<TaskWithSubtasks>

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskWithSubtasksById(taskId: Long): TaskWithSubtasks?

    @Query("SELECT * FROM task_completions WHERE targetEpochDay BETWEEN :startEpochDay AND :endEpochDay")
    fun observeCompletionsInRange(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<TaskCompletionEntity>>

    @Query("SELECT * FROM task_completions")
    fun observeAllCompletions(): Flow<List<TaskCompletionEntity>>

    @Query("SELECT * FROM task_completions WHERE targetEpochDay = :targetEpochDay")
    suspend fun getCompletionsForDateOnce(targetEpochDay: Long): List<TaskCompletionEntity>

    @Query("SELECT * FROM task_completions WHERE taskId = :taskId AND targetEpochDay = :targetEpochDay LIMIT 1")
    suspend fun getCompletion(taskId: Long, targetEpochDay: Long): TaskCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("UPDATE tasks SET dateEpochDay = :newEpochDay WHERE id = :taskId")
    suspend fun updateTaskDate(taskId: Long, newEpochDay: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletion(completion: TaskCompletionEntity): Long

    @Query("DELETE FROM task_completions WHERE taskId = :taskId AND targetEpochDay = :targetEpochDay")
    suspend fun deleteCompletion(taskId: Long, targetEpochDay: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtasks(subtasks: List<SubtaskEntity>)

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    suspend fun deleteSubtasksForTask(taskId: Long)

    @Query("UPDATE subtasks SET isCompleted = :isCompleted WHERE id = :subtaskId")
    suspend fun updateSubtaskCompletion(subtaskId: Long, isCompleted: Boolean)

    @Transaction
    suspend fun upsertTaskWithSubtasks(task: TaskEntity, subtasks: List<SubtaskEntity>): Long {
        val taskId = if (task.id == 0L) {
            insertTask(task)
        } else {
            updateTask(task)
            task.id
        }
        deleteSubtasksForTask(taskId)
        if (subtasks.isNotEmpty()) {
            val bound = subtasks.mapIndexed { idx, sub ->
                sub.copy(id = 0L, taskId = taskId, sortOrder = idx)
            }
            insertSubtasks(bound)
        }
        return taskId
    }
}
