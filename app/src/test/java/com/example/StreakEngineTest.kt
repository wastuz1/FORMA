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

    @Test
    fun `monthly heatmap produces full calendar weeks and filters by single habit`() {
        val today = KalaDate.of(2026, 12, 10)
        val habitA = Habit(id = "ha", title = "Minum Air", targetValue = 8, createdAtMillis = 0L)
        val habitB = Habit(id = "hb", title = "Baca Buku", targetValue = 1, createdAtMillis = 0L)

        val day1 = KalaDate.of(2026, 12, 1)
        val day2 = KalaDate.of(2026, 12, 2)
        val logs = mapOf(
            "ha_${day1.toIsoString()}" to HabitLog("ha_${day1.toIsoString()}", "ha", day1.toIsoString(), 8, true, note = "Penuh"),
            "ha_${day2.toIsoString()}" to HabitLog("ha_${day2.toIsoString()}", "ha", day2.toIsoString(), 4, false),
            "hb_${day1.toIsoString()}" to HabitLog("hb_${day1.toIsoString()}", "hb", day1.toIsoString(), 1, true),
        )

        val allMonthly = StreakEngine.buildMonthlyHeatmap(
            year = 2026,
            month = 12,
            activeHabits = listOf(habitA, habitB),
            logsByHabitAndDate = logs,
            todos = emptyList(),
            today = today,
            filterHabit = null,
        )
        assertEquals("Desember 2026", allMonthly.title)
        assertTrue(allMonthly.cells.size % 7 == 0)
        assertEquals(1, allMonthly.activeDaysCount)

        val filteredMonthly = StreakEngine.buildMonthlyHeatmap(
            year = 2026,
            month = 12,
            activeHabits = listOf(habitA, habitB),
            logsByHabitAndDate = logs,
            todos = emptyList(),
            today = today,
            filterHabit = habitA,
        )
        val dec1 = filteredMonthly.cells.first { it.date == day1 }
        val dec2 = filteredMonthly.cells.first { it.date == day2 }
        assertEquals(4, dec1.intensityLevel)
        assertEquals("Penuh", dec1.note)
        assertEquals(2, dec2.intensityLevel) // 4/8 = 50% -> level 2
        assertEquals(2, filteredMonthly.activeDaysCount)
        assertEquals(1, filteredMonthly.totalCompletionsCount)
    }

    @Test
    fun `month helpers handle year rollovers and leap years`() {
        assertEquals(29, KalaDate.daysInMonth(2024, 2))
        assertEquals(28, KalaDate.daysInMonth(2026, 2))
        assertEquals(2025 to 12, KalaDate.shiftMonth(2026, 1, -1))
        assertEquals(2027 to 1, KalaDate.shiftMonth(2026, 12, 1))
    }
}
