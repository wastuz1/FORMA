package com.example

import com.example.domain.DailyTodo
import com.example.domain.Habit
import com.example.domain.HabitLog
import com.example.domain.KalaDate
import com.example.domain.ScheduleType
import com.example.domain.StreakEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreakEngineTest {

    @Test
    fun `daily habit calculates unbroken streak across consecutive days`() {
        val today = KalaDate.of(2026, 11, 30)
        val habit = Habit(
            id = "h1",
            title = "Baca Buku",
            scheduleType = ScheduleType.DAILY,
            createdAtMillis = 0L,
        )
        val logs = listOf(
            HabitLog("h1_${today.toIsoString()}", "h1", today.toIsoString(), 1, true),
            HabitLog("h1_${today.minusDays(1).toIsoString()}", "h1", today.minusDays(1).toIsoString(), 1, true),
            HabitLog("h1_${today.minusDays(2).toIsoString()}", "h1", today.minusDays(2).toIsoString(), 1, true),
        ).associateBy { it.id }

        val result = StreakEngine.calculateHabitStreak(habit, logs, today)
        assertEquals(3, result.currentStreak)
        assertEquals(3, result.bestStreak)
        assertEquals(3, result.totalCompletions)
    }

    @Test
    fun `specific days habit skips unscheduled rest days without breaking streak`() {
        // 2026-11-30 is Monday (dayOfWeek = 1). Schedule: Mon (bit 0) & Fri (bit 4) -> mask = 1 + 16 = 17
        val monday = KalaDate.of(2026, 11, 30)
        val prevFriday = monday.minusDays(3) // 2026-11-27
        val prevMonday = monday.minusDays(7) // 2026-11-23
        val habit = Habit(
            id = "h2",
            title = "Latihan Kekuatan",
            scheduleType = ScheduleType.SPECIFIC_DAYS,
            scheduledDaysMask = 17,
            createdAtMillis = 0L,
        )
        val logs = listOf(
            HabitLog("h2_${monday.toIsoString()}", "h2", monday.toIsoString(), 1, true),
            HabitLog("h2_${prevFriday.toIsoString()}", "h2", prevFriday.toIsoString(), 1, true),
            HabitLog("h2_${prevMonday.toIsoString()}", "h2", prevMonday.toIsoString(), 1, true),
        ).associateBy { it.id }

        val result = StreakEngine.calculateHabitStreak(habit, logs, monday)
        assertEquals(3, result.currentStreak)
        assertEquals(3, result.bestStreak)
    }

    @Test
    fun `annual heatmap produces 364 days with intensity levels`() {
        val today = KalaDate.of(2026, 11, 30)
        val habit = Habit(id = "h1", title = "Meditasi", createdAtMillis = 0L)
        val logs = mapOf(
            "h1_${today.toIsoString()}" to HabitLog("h1_${today.toIsoString()}", "h1", today.toIsoString(), 1, true)
        )
        val todos = listOf(
            DailyTodo(id = "t1", title = "Kirim laporan", dateKey = today.toIsoString(), isCompleted = true)
        )

        val heatmap = StreakEngine.buildAnnualHeatmap(listOf(habit), logs, todos, today)
        assertEquals(364, heatmap.size)
        val todayCell = heatmap.first { it.date == today }
        assertEquals(1, todayCell.completedHabits)
        assertEquals(1, todayCell.completedTodos)
        assertTrue(todayCell.intensityLevel >= 3)
    }
}
