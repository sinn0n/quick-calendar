package com.oshiro.quickcalendar.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.oshiro.quickcalendar.domain.model.RecurrenceType
import com.oshiro.quickcalendar.domain.model.Subtask
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.model.WeekdayBitmask
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["dateEpochDay"]),
        Index(value = ["recurrenceType"])
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String? = null,
    val dateEpochDay: Long,
    val startTimeMinutes: Int? = null,
    val durationMinutes: Int? = null,
    val reminderOffsetMinutes: Int? = null,
    val recurrenceType: String = RecurrenceType.NONE.name,
    val recurrenceInterval: Int = 1,
    val recurrenceDaysOfWeek: Int = 0,
    val recurrenceEndEpochDay: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "task_completions",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["taskId", "targetEpochDay"], unique = true),
        Index(value = ["targetEpochDay"])
    ]
)
data class TaskCompletionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val taskId: Long,
    val targetEpochDay: Long,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["taskId"])]
)
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val taskId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

data class TaskWithSubtasks(
    @Embedded val task: TaskEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "taskId"
    )
    val subtasks: List<SubtaskEntity>
)

fun TaskWithSubtasks.toDomain(): Task {
    return Task(
        id = task.id,
        title = task.title,
        description = task.description,
        date = LocalDate.ofEpochDay(task.dateEpochDay),
        startTime = task.startTimeMinutes?.let { LocalTime.of(it / 60, it % 60) },
        durationMinutes = task.durationMinutes,
        reminderOffsetMinutes = task.reminderOffsetMinutes,
        recurrenceType = runCatching { RecurrenceType.valueOf(task.recurrenceType) }
            .getOrDefault(RecurrenceType.NONE),
        recurrenceInterval = task.recurrenceInterval.coerceAtLeast(1),
        recurrenceDaysOfWeek = WeekdayBitmask.fromBitmask(task.recurrenceDaysOfWeek),
        recurrenceEndDate = task.recurrenceEndEpochDay?.let { LocalDate.ofEpochDay(it) },
        subtasks = subtasks.sortedBy { it.sortOrder }.map { it.toDomain() },
        createdAt = task.createdAt
    )
}

fun SubtaskEntity.toDomain(): Subtask = Subtask(
    id = id,
    taskId = taskId,
    title = title,
    isCompleted = isCompleted,
    sortOrder = sortOrder
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description?.takeIf { it.isNotBlank() },
    dateEpochDay = date.toEpochDay(),
    startTimeMinutes = startTime?.let { it.hour * 60 + it.minute },
    durationMinutes = durationMinutes?.takeIf { it > 0 },
    reminderOffsetMinutes = reminderOffsetMinutes,
    recurrenceType = recurrenceType.name,
    recurrenceInterval = recurrenceInterval.coerceAtLeast(1),
    recurrenceDaysOfWeek = WeekdayBitmask.toBitmask(recurrenceDaysOfWeek),
    recurrenceEndEpochDay = recurrenceEndDate?.toEpochDay(),
    createdAt = createdAt
)

fun Subtask.toEntity(parentTaskId: Long, index: Int): SubtaskEntity = SubtaskEntity(
    id = id,
    taskId = parentTaskId,
    title = title,
    isCompleted = isCompleted,
    sortOrder = index
)
