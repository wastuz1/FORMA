package com.example.widgets

import android.content.Context
import com.example.data.local.KalaDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.WidgetGlassStyle
import com.example.domain.DailyTodo
import com.example.domain.Habit
import com.example.domain.HabitLog
import com.example.domain.HeatmapDay
import com.example.domain.KalaDate
import com.example.domain.MonthlyHeatmapData
import com.example.domain.StreakEngine
import com.example.domain.TodoPriority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn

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
    val monthlyHeatmap: MonthlyHeatmapData,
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

    fun observeSnapshot(
        context: Context,
        appWidgetId: Int? = null,
    ): Flow<FormaWidgetSnapshot> {
        val appContext = context.applicationContext
        val dao = KalaDatabase.getInstance(appContext).kalaDao()
        val prefs = UserPreferencesDataStore(appContext)

        return combine(
            dao.observeAllHabits(),
            dao.observeAllHabitLogs(),
            dao.observeAllTodos(),
            prefs.widgetGlassStyle,
            prefs.defaultFocusHabitId,
        ) { habitEntities, logEntities, todoEntities, glassStyle, defaultFocusId ->
            val allHabits = habitEntities
                .filter { !it.isArchived }
                .map { it.toDomain() }
            val allLogs = logEntities.map { it.toDomain() }
            val allTodos = todoEntities.map { it.toDomain() }
            val preferredHabitId = if (appWidgetId != null) {
                prefs.getFocusHabitForWidget(appWidgetId) ?: defaultFocusId
            } else {
                defaultFocusId
            }
            buildSnapshot(
                allHabits = allHabits,
                allLogs = allLogs,
                allTodos = allTodos,
                glassStyle = glassStyle,
                preferredHabitId = preferredHabitId,
            )
        }
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)
    }

    suspend fun loadSnapshot(
        context: Context,
        appWidgetId: Int? = null,
    ): FormaWidgetSnapshot {
        val appContext = context.applicationContext
        val dao = KalaDatabase.getInstance(appContext).kalaDao()
        val prefs = UserPreferencesDataStore(appContext)

        val allHabits = dao.getAllHabitsRaw()
            .filter { it.deletedAtMillis == null && !it.isArchived }
            .map { it.toDomain() }
        val allLogs = dao.getAllHabitLogsRaw().map { it.toDomain() }
        val allTodos = dao.getAllTodosRaw()
            .filter { it.deletedAtMillis == null }
            .map { it.toDomain() }

        val glassStyle = prefs.widgetGlassStyle.first()
        val preferredHabitId = if (appWidgetId != null) {
            prefs.getFocusHabitForWidget(appWidgetId) ?: prefs.defaultFocusHabitId.first()
        } else {
            prefs.defaultFocusHabitId.first()
        }

        return buildSnapshot(
            allHabits = allHabits,
            allLogs = allLogs,
            allTodos = allTodos,
            glassStyle = glassStyle,
            preferredHabitId = preferredHabitId,
        )
    }

    private fun buildSnapshot(
        allHabits: List<Habit>,
        allLogs: List<HabitLog>,
        allTodos: List<DailyTodo>,
        glassStyle: WidgetGlassStyle,
        preferredHabitId: String?,
    ): FormaWidgetSnapshot {
        val today = KalaDate.today()
        val todayKey = today.toIsoString()
        val logsMap = allLogs.associateBy { "${it.habitId}_${it.dateKey}" }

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
        val monthlyHeatmap = StreakEngine.buildMonthlyHeatmap(
            year = today.year,
            month = today.month,
            activeHabits = allHabits,
            logsByHabitAndDate = logsMap,
            todos = allTodos,
            today = today,
        )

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
            monthlyHeatmap = monthlyHeatmap,
            focusHabit = focusHabit,
        )
    }
}
