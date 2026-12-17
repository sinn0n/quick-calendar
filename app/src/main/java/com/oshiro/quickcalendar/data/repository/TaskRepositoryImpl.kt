package com.oshiro.quickcalendar.data.repository

import com.oshiro.quickcalendar.data.local.dao.TaskDao
import com.oshiro.quickcalendar.data.local.entity.TaskCompletionEntity
import com.oshiro.quickcalendar.data.local.entity.toDomain
import com.oshiro.quickcalendar.data.local.entity.toEntity
import com.oshiro.quickcalendar.domain.model.RecurrenceType
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.TaskInstance
import com.oshiro.quickcalendar.domain.recurrence.RecurrenceEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {

    private val instanceComparator = compareBy<TaskInstance>(
        { it.task.startTime != null },
        { it.task.startTime },
        { it.task.id }
    )

    override fun observeTasksInRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<Map<LocalDate, List<TaskInstance>>> {
        return combine(
            taskDao.observeAllTasksWithSubtasks(),
            taskDao.observeCompletionsInRange(startDate.toEpochDay(), endDate.toEpochDay())
        ) { tasksWithSubtasks, completions ->
            val completionMap = completions.associateBy { it.taskId to it.targetEpochDay }
            buildRangeMap(
                tasks = tasksWithSubtasks.map { it.toDomain() },
                completionMap = completionMap,
                startDate = startDate,
                endDate = endDate
            )
        }
    }

    override fun observeTasksForDate(date: LocalDate): Flow<List<TaskInstance>> {
        return observeTasksInRange(date, date).map { it[date].orEmpty() }
    }

    override fun observeOverdueTasks(today: LocalDate): Flow<List<TaskInstance>> {
        return combine(
            taskDao.observeAllTasksWithSubtasks(),
            taskDao.observeAllCompletions()
        ) { tasksWithSubtasks, completions ->
            val completionSet = completions.map { it.taskId to it.targetEpochDay }.toSet()
            tasksWithSubtasks
                .asSequence()
                .map { it.toDomain() }
                .filter { it.recurrenceType == RecurrenceType.NONE && it.date.isBefore(today) }
                .filter { (it.id to it.date.toEpochDay()) !in completionSet }
                .map { task ->
                    TaskInstance(
                        task = task,
                        targetDate = task.date,
                        isCompleted = false,
                        completedAt = null
                    )
                }
                .sortedWith(compareBy<TaskInstance>({ it.targetDate }, { it.task.startTime != null }, { it.task.startTime }))
                .toList()
        }
    }

    override suspend fun getTasksForDateOnce(date: LocalDate): List<TaskInstance> {
        val tasks = taskDao.getAllTasksWithSubtasksOnce().map { it.toDomain() }
        val completions = taskDao.getCompletionsForDateOnce(date.toEpochDay())
            .associateBy { it.taskId to it.targetEpochDay }
        return buildRangeMap(tasks, completions, date, date)[date].orEmpty()
    }

    override suspend fun getTasksInRangeOnce(
        startDate: LocalDate,
        endDate: LocalDate
    ): Map<LocalDate, List<TaskInstance>> {
        val tasks = taskDao.getAllTasksWithSubtasksOnce().map { it.toDomain() }
        val result = linkedMapOf<LocalDate, List<TaskInstance>>()
        var cursor = startDate
        while (!cursor.isAfter(endDate)) {
            val completions = taskDao.getCompletionsForDateOnce(cursor.toEpochDay())
                .associateBy { it.taskId to it.targetEpochDay }
            val dayList = buildRangeMap(tasks, completions, cursor, cursor)[cursor].orEmpty()
            if (dayList.isNotEmpty()) {
                result[cursor] = dayList
            }
            cursor = cursor.plusDays(1)
        }
        return result
    }

    override suspend fun getTaskById(taskId: Long): Task? {
        return taskDao.getTaskWithSubtasksById(taskId)?.toDomain()
    }

    override suspend fun getAllTasksOnce(): List<Task> {
        return taskDao.getAllTasksWithSubtasksOnce().map { it.toDomain() }
    }

    override suspend fun upsertTask(task: Task): Long {
        val entity = task.toEntity()
        val subtaskEntities = task.subtasks
            .filter { it.title.isNotBlank() }
            .mapIndexed { index, subtask -> subtask.toEntity(task.id, index) }
        return taskDao.upsertTaskWithSubtasks(entity, subtaskEntities)
    }

    override suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTaskById(taskId)
    }

    override suspend fun setTaskCompleted(taskId: Long, targetDate: LocalDate, completed: Boolean) {
        val epochDay = targetDate.toEpochDay()
        if (completed) {
            taskDao.insertCompletion(
                TaskCompletionEntity(
                    taskId = taskId,
                    targetEpochDay = epochDay,
                    completedAt = System.currentTimeMillis()
                )
            )
        } else {
            taskDao.deleteCompletion(taskId, epochDay)
        }
    }

    override suspend fun toggleTaskCompleted(taskId: Long, targetDate: LocalDate): Boolean {
        val epochDay = targetDate.toEpochDay()
        val existing = taskDao.getCompletion(taskId, epochDay)
        return if (existing == null) {
            taskDao.insertCompletion(
                TaskCompletionEntity(
                    taskId = taskId,
                    targetEpochDay = epochDay,
                    completedAt = System.currentTimeMillis()
                )
            )
            true
        } else {
            taskDao.deleteCompletion(taskId, epochDay)
            false
        }
    }

    override suspend fun toggleSubtask(subtaskId: Long, isCompleted: Boolean) {
        taskDao.updateSubtaskCompletion(subtaskId, isCompleted)
    }

    override suspend fun moveTaskToDate(taskId: Long, newDate: LocalDate) {
        taskDao.updateTaskDate(taskId, newDate.toEpochDay())
    }

    private fun buildRangeMap(
        tasks: List<Task>,
        completionMap: Map<Pair<Long, Long>, TaskCompletionEntity>,
        startDate: LocalDate,
        endDate: LocalDate
    ): Map<LocalDate, List<TaskInstance>> {
        val grouped = linkedMapOf<LocalDate, MutableList<TaskInstance>>()
        for (task in tasks) {
            val occurrenceDates = RecurrenceEngine.expandTask(task, startDate, endDate)
            for (date in occurrenceDates) {
                val completion = completionMap[task.id to date.toEpochDay()]
                val instance = TaskInstance(
                    task = task,
                    targetDate = date,
                    isCompleted = completion != null,
                    completedAt = completion?.completedAt
                )
                grouped.getOrPut(date) { mutableListOf() }.add(instance)
            }
        }
        return grouped.mapValues { (_, list) -> list.sortedWith(instanceComparator) }
    }
}
