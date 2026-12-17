package com.oshiro.quickcalendar.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.oshiro.quickcalendar.data.local.QuickCalendarDatabase
import com.oshiro.quickcalendar.domain.model.RecurrenceType
import com.oshiro.quickcalendar.domain.model.Subtask
import com.oshiro.quickcalendar.domain.model.Task
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class TaskRepositoryRoomTest {

    private lateinit var database: QuickCalendarDatabase
    private lateinit var repository: TaskRepositoryImpl

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, QuickCalendarDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TaskRepositoryImpl(database.taskDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `upsert persists subtasks and sorts all-day before timed tasks chronologically`() = runTest {
        val day = LocalDate.of(2026, 12, 18)

        val timedLateId = repository.upsertTask(
            Task(title = "Dinner", date = day, startTime = LocalTime.of(19, 30), durationMinutes = 60)
        )
        val allDayId = repository.upsertTask(
            Task(
                title = "Big Project Prep",
                description = "Finish slides",
                date = day,
                subtasks = listOf(
                    Subtask(title = "Draft outline"),
                    Subtask(title = "Review metrics")
                )
            )
        )
        val timedEarlyId = repository.upsertTask(
            Task(title = "Morning Sync", date = day, startTime = LocalTime.of(9, 0))
        )

        val dayTasks = repository.observeTasksForDate(day).first()
        assertEquals(3, dayTasks.size)
        assertEquals(allDayId, dayTasks[0].task.id)
        assertEquals(timedEarlyId, dayTasks[1].task.id)
        assertEquals(timedLateId, dayTasks[2].task.id)
        assertEquals(2, dayTasks[0].task.subtasks.size)
        assertEquals("Draft outline", dayTasks[0].task.subtasks[0].title)

        // Toggle subtask completion
        val firstSubtaskId = dayTasks[0].task.subtasks[0].id
        repository.toggleSubtask(firstSubtaskId, true)
        val reloaded = repository.getTaskById(allDayId)
        assertNotNull(reloaded)
        assertTrue(reloaded!!.subtasks[0].isCompleted)
        assertFalse(reloaded.subtasks[1].isCompleted)

        // Deleting task cascades subtasks
        repository.deleteTask(allDayId)
        assertNull(repository.getTaskById(allDayId))
    }

    @Test
    fun `recurring task completion applies only to target date`() = runTest {
        val day1 = LocalDate.of(2026, 12, 18)
        val day2 = LocalDate.of(2026, 12, 19)
        val day3 = LocalDate.of(2026, 12, 20)

        val id = repository.upsertTask(
            Task(
                title = "Take vitamins",
                date = day1,
                startTime = LocalTime.of(8, 0),
                recurrenceType = RecurrenceType.DAILY
            )
        )

        val nowCompleted = repository.toggleTaskCompleted(id, day2)
        assertTrue(nowCompleted)

        val range = repository.observeTasksInRange(day1, day3).first()
        assertFalse(range[day1]!!.single().isCompleted)
        assertTrue(range[day2]!!.single().isCompleted)
        assertFalse(range[day3]!!.single().isCompleted)

        // Toggle off
        val afterSecondToggle = repository.toggleTaskCompleted(id, day2)
        assertFalse(afterSecondToggle)
        assertFalse(repository.getTasksForDateOnce(day2).single().isCompleted)
    }

    @Test
    fun `overdue tasks only include uncompleted past non-recurring tasks and support rollover`() = runTest {
        val today = LocalDate.of(2026, 12, 20)
        val yesterday = today.minusDays(1)

        val overdueId = repository.upsertTask(Task(title = "Send invoice", date = yesterday))
        val completedPastId = repository.upsertTask(Task(title = "Done yesterday", date = yesterday))
        repository.setTaskCompleted(completedPastId, yesterday, true)
        repository.upsertTask(
            Task(title = "Daily habit", date = yesterday, recurrenceType = RecurrenceType.DAILY)
        )
        repository.upsertTask(Task(title = "Today task", date = today))

        val overdue = repository.observeOverdueTasks(today).first()
        assertEquals(1, overdue.size)
        assertEquals(overdueId, overdue[0].task.id)

        // Move overdue task to today
        repository.moveTaskToDate(overdueId, today)
        assertTrue(repository.observeOverdueTasks(today).first().isEmpty())
        assertEquals(3, repository.getTasksForDateOnce(today).size)
    }
}
