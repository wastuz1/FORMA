package com.example.widgets

import android.content.Context
import com.example.data.local.KalaDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.WidgetGlassStyle
import com.example.domain.DailyTodo
import com.example.domain.Habit
import com.example.domain.HeatmapDay
import com.example.domain.KalaDate
import com.example.domain.StreakEngine
import com.example.domain.TodoPriority
import kotlinx.coroutines.flow.first

data class WidgetHabitItem(
    val habit: Habit,
    val progressValue: Int,
    val isCompleted: Boolean,
    val currentStreak: Int,
)

data class FormaWidgetSnapshot(
    val today: KalaDate,
    val todayKey: String,
    val glassStyle: WidgetGlassStyle,
    val scheduledHabits: List<WidgetHabitItem>,
    val todosToday: List<DailyTodo>,
    val completedHabitsCount: Int,
    val totalHabitsCount: Int,
    val completedTodosCount: Int,
    val totalTodosCount: Int,
    val consistencyScore: Int,
    val perfectDayStreak: Int,
    val heatmap84Days: List<HeatmapDay>,
    val focusHabit: WidgetHabitItem?,
) {
    val totalItems: Int get() = totalHabitsCount + totalTodosCount
    val completedItems: Int get() = completedHabitsCount + completedTodosCount
    val remainingItems: Int get() = (totalItems - completedItems).coerceAtLeast(0)
    val progressFraction: Float
        get() = if (totalItems == 0) 0f else (completedItems.toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)
    val progressPercent: Int get() = (progressFraction * 100f).toInt()
}

object WidgetDataProvider {

    suspend fun loadSnapshot(
        context: Context,
        appWidgetId: Int? = null,
    ): FormaWidgetSnapshot {
        val appContext = context.applicationContext
        val dao = KalaDatabase.getInstance(appContext).kalaDao()
        val prefs = UserPreferencesDataStore(appContext)

        val today = KalaDate.today()
        val todayKey = today.toIsoString()

        val allHabits = dao.getAllHabitsRaw()
            .filter { it.deletedAtMillis == null && !it.isArchived }
            .map { it.toDomain() }
        val allLogs = dao.getAllHabitLogsRaw().map { it.toDomain() }
        val logsMap = allLogs.associateBy { "${it.habitId}_${it.dateKey}" }
        val allTodos = dao.getAllTodosRaw()
            .filter { it.deletedAtMillis == null }
            .map { it.toDomain() }

        val scheduledHabits = allHabits
            .filter { it.isScheduledOn(today) }
            .sortedWith(compareBy({ it.timeOfDay.sortRank }, { it.sortOrder }, { it.createdAtMillis }))
            .map { habit ->
                val log = logsMap["${habit.id}_$todayKey"]
                val streak = StreakEngine.calculateHabitStreak(habit, logsMap, today)
                WidgetHabitItem(
                    habit = habit,
                    progressValue = log?.progressValue ?: 0,
                    isCompleted = log?.isCompleted == true,
                    currentStreak = streak.currentStreak,
                )
            }

        val todosToday = allTodos
            .filter { it.dateKey == todayKey }
            .sortedWith(compareBy<DailyTodo> { it.isCompleted }.thenByDescending { it.priority == TodoPriority.HIGH })

        val consistency = StreakEngine.calculateConsistencyBreakdown(allHabits, logsMap, allTodos, today)
        val heatmap84 = StreakEngine.buildAnnualHeatmap(allHabits, logsMap, allTodos, today).takeLast(84)

        val glassStyle = prefs.widgetGlassStyle.first()
        val preferredHabitId = if (appWidgetId != null) {
            prefs.getFocusHabitForWidget(appWidgetId)
        } else {
            prefs.defaultFocusHabitId.first()
        }

        val focusHabit = scheduledHabits.firstOrNull { it.habit.id == preferredHabitId }
            ?: allHabits.firstOrNull { it.id == preferredHabitId }?.let { habit ->
                val log = logsMap["${habit.id}_$todayKey"]
                val streak = StreakEngine.calculateHabitStreak(habit, logsMap, today)
                WidgetHabitItem(
                    habit = habit,
                    progressValue = log?.progressValue ?: 0,
                    isCompleted = log?.isCompleted == true,
                    currentStreak = streak.currentStreak,
                )
            }
            ?: scheduledHabits.firstOrNull { !it.isCompleted }
            ?: scheduledHabits.firstOrNull()
            ?: allHabits.firstOrNull()?.let { habit ->
                val log = logsMap["${habit.id}_$todayKey"]
                val streak = StreakEngine.calculateHabitStreak(habit, logsMap, today)
                WidgetHabitItem(
                    habit = habit,
                    progressValue = log?.progressValue ?: 0,
                    isCompleted = log?.isCompleted == true,
                    currentStreak = streak.currentStreak,
                )
            }

        return FormaWidgetSnapshot(
            today = today,
            todayKey = todayKey,
            glassStyle = glassStyle,
            scheduledHabits = scheduledHabits,
            todosToday = todosToday,
            completedHabitsCount = scheduledHabits.count { it.isCompleted },
            totalHabitsCount = scheduledHabits.size,
            completedTodosCount = todosToday.count { it.isCompleted },
            totalTodosCount = todosToday.size,
            consistencyScore = consistency.overallScore,
            perfectDayStreak = consistency.perfectDayStreak,
            heatmap84Days = heatmap84,
            focusHabit = focusHabit,
        )
    }
}
