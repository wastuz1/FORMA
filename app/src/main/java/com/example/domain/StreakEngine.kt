package com.example.domain

import kotlin.math.roundToInt

data class HabitStreakInfo(
    val habitId: String,
    val currentStreak: Int,
    val bestStreak: Int,
    val adherenceRate30d: Int, // 0..100
    val totalCompletions: Int,
    val weeklyCompletedCount: Int,
)

data class HeatmapDay(
    val date: KalaDate,
    val dateKey: String,
    val completedHabits: Int,
    val scheduledHabits: Int,
    val completedTodos: Int,
    val intensityLevel: Int, // 0..4
)

data class MonthlyHeatmapCell(
    val date: KalaDate,
    val dateKey: String,
    val isInMonth: Boolean,
    val isFuture: Boolean,
    val isScheduled: Boolean,
    val completedHabits: Int,
    val scheduledHabits: Int,
    val completedTodos: Int,
    val progressValue: Int,
    val targetValue: Int,
    val intensityLevel: Int, // 0..4
    val note: String = "",
)

data class MonthlyHeatmapData(
    val year: Int,
    val month: Int, // 1..12
    val title: String,
    val cells: List<MonthlyHeatmapCell>, // multiple of 7 (Mon..Sun rows)
    val activeDaysCount: Int,
    val totalCompletionsCount: Int,
    val scheduledDaysCount: Int,
    val completionRatePercent: Int,
)

data class DayCompletionBar(
    val date: KalaDate,
    val completedHabits: Int,
    val scheduledHabits: Int,
    val completedTodos: Int,
    val completionRatio: Float,
)

data class ConsistencyBreakdown(
    val overallScore: Int, // 0..100
    val completionRatePercent: Int,
    val streakStabilityPercent: Int,
    val weeklyTargetAdherencePercent: Int,
    val perfectDayStreak: Int,
    val longestPerfectDayStreak: Int,
    val totalCompletionsAllTime: Int,
)

data class WeeklyReviewSummary(
    val weekStart: KalaDate,
    val weekKey: String,
    val dailyBars: List<DayCompletionBar>,
    val weeklyCompletionPercent: Int,
    val previousWeekDeltaPercent: Int,
    val totalHabitsCompleted: Int,
    val totalTodosCompleted: Int,
    val strongestHabit: Pair<Habit, Int>?,
    val needsAttentionHabit: Pair<Habit, Int>?,
)

object StreakEngine {

    fun calculateHabitStreak(
        habit: Habit,
        logsByHabitAndDate: Map<String, HabitLog>,
        today: KalaDate = KalaDate.today(),
    ): HabitStreakInfo {
        fun isDone(date: KalaDate): Boolean {
            val log = logsByHabitAndDate["${habit.id}_${date.toIsoString()}"]
            return log?.isCompleted == true
        }

        val currentMonday = today.startOfWeek()
        val weeklyCompletedCount = (0..6).count { isDone(currentMonday.plusDays(it.toLong())) }

        val createdEpoch = millisToLocalDate(habit.createdAtMillis).epochDay
        val earliestEpoch = minOf(createdEpoch, today.minusDays(364).epochDay)

        val (currentStreak, bestStreak) = when (habit.scheduleType) {
            ScheduleType.DAILY, ScheduleType.SPECIFIC_DAYS -> {
                var current = 0
                var cursor = today
                // Allow today to still be open without wiping out yesterday's unbroken streak
                if (habit.isScheduledOn(today) && isDone(today)) {
                    current = 1
                    cursor = today.minusDays(1)
                } else {
                    cursor = today.minusDays(1)
                }
                while (cursor.epochDay >= earliestEpoch && cursor.epochDay >= today.minusDays(730).epochDay) {
                    if (habit.isScheduledOn(cursor)) {
                        if (isDone(cursor)) {
                            current++
                        } else {
                            break
                        }
                    }
                    cursor = cursor.minusDays(1)
                }

                // Best streak across last 365 days (or since creation)
                var best = 0
                var running = 0
                var scan = KalaDate(earliestEpoch)
                while (scan <= today) {
                    if (habit.isScheduledOn(scan)) {
                        if (isDone(scan)) {
                            running++
                            if (running > best) best = running
                        } else if (scan < today) {
                            running = 0
                        }
                    }
                    scan = scan.plusDays(1)
                }
                current to maxOf(best, current)
            }

            ScheduleType.WEEKLY_TARGET -> {
                // Current streak counts consecutive weeks meeting weeklyTargetCount
                val target = habit.weeklyTargetCount.coerceIn(1, 7)
                var current = if (weeklyCompletedCount >= target) 1 else 0
                var weekCursor = currentMonday.minusDays(7)
                val earliestWeek = KalaDate(earliestEpoch).startOfWeek()
                while (weekCursor >= earliestWeek) {
                    val count = (0..6).count { isDone(weekCursor.plusDays(it.toLong())) }
                    if (count >= target) {
                        current++
                        weekCursor = weekCursor.minusDays(7)
                    } else {
                        break
                    }
                }

                var best = 0
                var running = 0
                var scanWeek = earliestWeek
                while (scanWeek <= currentMonday) {
                    val count = (0..6).count { isDone(scanWeek.plusDays(it.toLong())) }
                    if (count >= target) {
                        running++
                        if (running > best) best = running
                    } else if (scanWeek < currentMonday) {
                        running = 0
                    }
                    scanWeek = scanWeek.plusDays(7)
                }
                current to maxOf(best, current)
            }
        }

        // 30-day adherence rate
        val windowStart = maxOf(today.minusDays(29), KalaDate(createdEpoch))
        var scheduledDays30d = 0
        var completedDays30d = 0
        var scan = windowStart
        while (scan <= today) {
            if (habit.isScheduledOn(scan)) {
                scheduledDays30d++
                if (isDone(scan)) completedDays30d++
            }
            scan = scan.plusDays(1)
        }
        val adherence30d = if (habit.scheduleType == ScheduleType.WEEKLY_TARGET) {
            val weeks = (((today.epochDay - windowStart.epochDay).coerceAtLeast(6) + 1) / 7.0)
            val expected = (weeks * habit.weeklyTargetCount).roundToInt().coerceAtLeast(1)
            val doneInWindow = (0..29).count { isDone(today.minusDays(it.toLong())) }
            ((doneInWindow.toFloat() / expected) * 100f).roundToInt().coerceIn(0, 100)
        } else {
            if (scheduledDays30d == 0) 0 else ((completedDays30d.toFloat() / scheduledDays30d) * 100f).roundToInt().coerceIn(0, 100)
        }

        val totalCompletions = logsByHabitAndDate.values.count { it.habitId == habit.id && it.isCompleted }

        return HabitStreakInfo(
            habitId = habit.id,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            adherenceRate30d = adherence30d,
            totalCompletions = totalCompletions,
            weeklyCompletedCount = weeklyCompletedCount,
        )
    }

    fun calculateConsistencyBreakdown(
        activeHabits: List<Habit>,
        logsByHabitAndDate: Map<String, HabitLog>,
        todos: List<DailyTodo>,
        today: KalaDate = KalaDate.today(),
    ): ConsistencyBreakdown {
        if (activeHabits.isEmpty()) {
            return ConsistencyBreakdown(
                overallScore = 0,
                completionRatePercent = 0,
                streakStabilityPercent = 0,
                weeklyTargetAdherencePercent = 0,
                perfectDayStreak = 0,
                longestPerfectDayStreak = 0,
                totalCompletionsAllTime = logsByHabitAndDate.values.count { it.isCompleted },
            )
        }

        val streaks = activeHabits.map { calculateHabitStreak(it, logsByHabitAndDate, today) }
        val avgAdherence = streaks.map { it.adherenceRate30d }.average().roundToInt().coerceIn(0, 100)

        val activeStreaksRatio = (streaks.count { it.currentStreak > 0 }.toFloat() / activeHabits.size) * 100f
        val streakStability = activeStreaksRatio.roundToInt().coerceIn(0, 100)

        // Weekly adherence + recent todo follow-through
        val monday = today.startOfWeek()
        val weekDays = (0..6).map { monday.plusDays(it.toLong()) }.filter { it <= today }
        var weekScheduled = 0
        var weekDone = 0
        weekDays.forEach { d ->
            activeHabits.filter { it.isScheduledOn(d) }.forEach { h ->
                weekScheduled++
                if (logsByHabitAndDate["${h.id}_${d.toIsoString()}"]?.isCompleted == true) {
                    weekDone++
                }
            }
        }
        val recentTodos = todos.filter {
            val d = KalaDate.parse(it.dateKey)
            d != null && d >= today.minusDays(13) && d <= today
        }
        val todoRate = if (recentTodos.isEmpty()) 100f else (recentTodos.count { it.isCompleted }.toFloat() / recentTodos.size) * 100f
        val habitWeekRate = if (weekScheduled == 0) avgAdherence.toFloat() else (weekDone.toFloat() / weekScheduled) * 100f
        val weeklyAdherence = ((habitWeekRate * 0.75f) + (todoRate * 0.25f)).roundToInt().coerceIn(0, 100)

        val overall = (avgAdherence * 0.60f + streakStability * 0.20f + weeklyAdherence * 0.20f)
            .roundToInt()
            .coerceIn(0, 100)

        // Perfect day streak (all scheduled habits on that day completed)
        fun isPerfectDay(d: KalaDate): Boolean {
            val scheduled = activeHabits.filter { it.isScheduledOn(d) && millisToLocalDate(it.createdAtMillis) <= d }
            if (scheduled.isEmpty()) return false
            return scheduled.all { logsByHabitAndDate["${it.id}_${d.toIsoString()}"]?.isCompleted == true }
        }

        var perfectStreak = 0
        var cursor = if (isPerfectDay(today)) {
            perfectStreak = 1
            today.minusDays(1)
        } else {
            today.minusDays(1)
        }
        val lookbackLimit = today.minusDays(364)
        while (cursor >= lookbackLimit) {
            if (isPerfectDay(cursor)) {
                perfectStreak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }

        var longestPerfect = 0
        var run = 0
        var scan = lookbackLimit
        while (scan <= today) {
            if (isPerfectDay(scan)) {
                run++
                if (run > longestPerfect) longestPerfect = run
            } else if (scan < today) {
                run = 0
            }
            scan = scan.plusDays(1)
        }

        return ConsistencyBreakdown(
            overallScore = overall,
            completionRatePercent = avgAdherence,
            streakStabilityPercent = streakStability,
            weeklyTargetAdherencePercent = weeklyAdherence,
            perfectDayStreak = perfectStreak,
            longestPerfectDayStreak = maxOf(longestPerfect, perfectStreak),
            totalCompletionsAllTime = logsByHabitAndDate.values.count { it.isCompleted },
        )
    }

    /**
     * Generates a 52-week (364-day) calendar heatmap aligned to Monday..Sunday columns ending on the current week's Sunday.
     * Optionally filters to a single [filterHabit] for habit-specific consistency visualization.
     */
    fun buildAnnualHeatmap(
        activeHabits: List<Habit>,
        logsByHabitAndDate: Map<String, HabitLog>,
        todos: List<DailyTodo>,
        today: KalaDate = KalaDate.today(),
        filterHabit: Habit? = null,
    ): List<HeatmapDay> {
        val currentSunday = today.startOfWeek().plusDays(6)
        val gridStart = currentSunday.minusDays(52L * 7L - 1L) // 52 full weeks = 364 days
        val todosByDate = todos.groupBy { it.dateKey }

        val days = ArrayList<HeatmapDay>(364)
        var cursor = gridStart
        while (cursor <= currentSunday) {
            val key = cursor.toIsoString()
            if (cursor > today) {
                days.add(
                    HeatmapDay(
                        date = cursor,
                        dateKey = key,
                        completedHabits = 0,
                        scheduledHabits = 0,
                        completedTodos = 0,
                        intensityLevel = 0,
                    )
                )
            } else if (filterHabit != null) {
                val isScheduled = filterHabit.isScheduledOn(cursor) &&
                    millisToLocalDate(filterHabit.createdAtMillis) <= cursor
                val log = logsByHabitAndDate["${filterHabit.id}_$key"]
                val completed = if (log?.isCompleted == true) 1 else 0
                val progress = log?.progressValue ?: 0
                val target = filterHabit.targetValue.coerceAtLeast(1)
                val level = singleHabitIntensity(completed == 1, progress, target)
                days.add(
                    HeatmapDay(
                        date = cursor,
                        dateKey = key,
                        completedHabits = completed,
                        scheduledHabits = if (isScheduled) 1 else 0,
                        completedTodos = 0,
                        intensityLevel = level,
                    )
                )
            } else {
                val scheduled = activeHabits.filter {
                    it.isScheduledOn(cursor) && millisToLocalDate(it.createdAtMillis) <= cursor
                }
                val completedHabits = activeHabits.count { h ->
                    logsByHabitAndDate["${h.id}_$key"]?.isCompleted == true
                }
                val completedTodos = todosByDate[key]?.count { it.isCompleted } ?: 0
                val denominator = maxOf(scheduled.size, 1)
                val ratio = if (activeHabits.isEmpty() && completedTodos == 0) {
                    0f
                } else {
                    (completedHabits.toFloat() + (completedTodos * 0.25f)) / denominator.toFloat()
                }
                val level = when {
                    completedHabits == 0 && completedTodos == 0 -> 0
                    ratio < 0.34f -> 1
                    ratio < 0.67f -> 2
                    ratio < 1.0f -> 3
                    else -> 4
                }
                days.add(
                    HeatmapDay(
                        date = cursor,
                        dateKey = key,
                        completedHabits = completedHabits,
                        scheduledHabits = scheduled.size,
                        completedTodos = completedTodos,
                        intensityLevel = level,
                    )
                )
            }
            cursor = cursor.plusDays(1)
        }
        return days
    }

    /**
     * Generates a 7-column (Mon..Sun) calendar heatmap for a specific [year] and [month].
     * Supports both overall consistency and single-habit filtering via [filterHabit].
     */
    fun buildMonthlyHeatmap(
        year: Int,
        month: Int,
        activeHabits: List<Habit>,
        logsByHabitAndDate: Map<String, HabitLog>,
        todos: List<DailyTodo>,
        today: KalaDate = KalaDate.today(),
        filterHabit: Habit? = null,
    ): MonthlyHeatmapData {
        val monthStart = KalaDate.of(year, month, 1)
        val daysCount = KalaDate.daysInMonth(year, month)
        val monthEnd = KalaDate.of(year, month, daysCount)
        val gridStart = monthStart.startOfWeek()
        val gridEnd = monthEnd.startOfWeek().plusDays(6)
        val todosByDate = todos.groupBy { it.dateKey }

        val cells = mutableListOf<MonthlyHeatmapCell>()
        var activeDays = 0
        var totalCompletions = 0
        var scheduledDays = 0
        var totalScheduledSlots = 0
        var totalDoneSlots = 0

        var cursor = gridStart
        while (cursor <= gridEnd) {
            val inMonth = cursor.year == year && cursor.month == month
            val isFuture = cursor > today
            val key = cursor.toIsoString()

            val cell = if (!inMonth || isFuture) {
                MonthlyHeatmapCell(
                    date = cursor,
                    dateKey = key,
                    isInMonth = inMonth,
                    isFuture = isFuture,
                    isScheduled = false,
                    completedHabits = 0,
                    scheduledHabits = 0,
                    completedTodos = 0,
                    progressValue = 0,
                    targetValue = filterHabit?.targetValue ?: 1,
                    intensityLevel = 0,
                )
            } else if (filterHabit != null) {
                val isScheduled = filterHabit.isScheduledOn(cursor) &&
                    millisToLocalDate(filterHabit.createdAtMillis) <= cursor
                val log = logsByHabitAndDate["${filterHabit.id}_$key"]
                val isDone = log?.isCompleted == true
                val progress = log?.progressValue ?: 0
                val target = filterHabit.targetValue.coerceAtLeast(1)
                val level = singleHabitIntensity(isDone, progress, target)

                if (isScheduled) {
                    scheduledDays++
                    totalScheduledSlots++
                    if (isDone) totalDoneSlots++
                }
                if (level > 0) activeDays++
                if (isDone) totalCompletions++

                MonthlyHeatmapCell(
                    date = cursor,
                    dateKey = key,
                    isInMonth = true,
                    isFuture = false,
                    isScheduled = isScheduled,
                    completedHabits = if (isDone) 1 else 0,
                    scheduledHabits = if (isScheduled) 1 else 0,
                    completedTodos = 0,
                    progressValue = progress,
                    targetValue = target,
                    intensityLevel = level,
                    note = log?.note.orEmpty(),
                )
            } else {
                val scheduled = activeHabits.filter {
                    it.isScheduledOn(cursor) && millisToLocalDate(it.createdAtMillis) <= cursor
                }
                val completedHabits = activeHabits.count { h ->
                    logsByHabitAndDate["${h.id}_$key"]?.isCompleted == true
                }
                val completedTodos = todosByDate[key]?.count { it.isCompleted } ?: 0
                val denominator = maxOf(scheduled.size, 1)
                val ratio = if (activeHabits.isEmpty() && completedTodos == 0) {
                    0f
                } else {
                    (completedHabits.toFloat() + (completedTodos * 0.25f)) / denominator.toFloat()
                }
                val level = when {
                    completedHabits == 0 && completedTodos == 0 -> 0
                    ratio < 0.34f -> 1
                    ratio < 0.67f -> 2
                    ratio < 1.0f -> 3
                    else -> 4
                }

                if (scheduled.isNotEmpty()) scheduledDays++
                totalScheduledSlots += scheduled.size
                totalDoneSlots += scheduled.count { h ->
                    logsByHabitAndDate["${h.id}_$key"]?.isCompleted == true
                }
                if (level > 0) activeDays++
                totalCompletions += completedHabits + completedTodos

                MonthlyHeatmapCell(
                    date = cursor,
                    dateKey = key,
                    isInMonth = true,
                    isFuture = false,
                    isScheduled = scheduled.isNotEmpty(),
                    completedHabits = completedHabits,
                    scheduledHabits = scheduled.size,
                    completedTodos = completedTodos,
                    progressValue = completedHabits,
                    targetValue = scheduled.size,
                    intensityLevel = level,
                )
            }
            cells.add(cell)
            cursor = cursor.plusDays(1)
        }

        val ratePercent = if (totalScheduledSlots == 0) {
            if (activeDays > 0) 100 else 0
        } else {
            ((totalDoneSlots.toFloat() / totalScheduledSlots.toFloat()) * 100f)
                .roundToInt()
                .coerceIn(0, 100)
        }

        return MonthlyHeatmapData(
            year = year,
            month = month,
            title = monthStart.formatMonthYearIndonesian(),
            cells = cells,
            activeDaysCount = activeDays,
            totalCompletionsCount = totalCompletions,
            scheduledDaysCount = scheduledDays,
            completionRatePercent = ratePercent,
        )
    }

    private fun singleHabitIntensity(
        isCompleted: Boolean,
        progressValue: Int,
        targetValue: Int,
    ): Int {
        if (isCompleted) return 4
        if (progressValue <= 0) return 0
        val ratio = progressValue.toFloat() / targetValue.coerceAtLeast(1).toFloat()
        return when {
            ratio < 0.34f -> 1
            ratio < 0.67f -> 2
            else -> 3
        }
    }

    fun buildWeeklyReviewSummary(
        weekStart: KalaDate,
        activeHabits: List<Habit>,
        logsByHabitAndDate: Map<String, HabitLog>,
        todos: List<DailyTodo>,
        today: KalaDate = KalaDate.today(),
    ): WeeklyReviewSummary {
        val todosByDate = todos.groupBy { it.dateKey }

        fun calcWeekMetrics(monday: KalaDate): Triple<List<DayCompletionBar>, Int, Pair<Int, Int>> {
            val bars = (0..6).map { offset ->
                val day = monday.plusDays(offset.toLong())
                val key = day.toIsoString()
                val scheduled = if (day > today) emptyList() else activeHabits.filter { it.isScheduledOn(day) }
                val completedHabits = if (day > today) 0 else activeHabits.count {
                    logsByHabitAndDate["${it.id}_$key"]?.isCompleted == true
                }
                val completedTodos = if (day > today) 0 else (todosByDate[key]?.count { it.isCompleted } ?: 0)
                val ratio = if (scheduled.isEmpty()) 0f else (completedHabits.toFloat() / scheduled.size).coerceIn(0f, 1f)
                DayCompletionBar(
                    date = day,
                    completedHabits = completedHabits,
                    scheduledHabits = scheduled.size,
                    completedTodos = completedTodos,
                    completionRatio = ratio,
                )
            }
            val totalScheduled = bars.sumOf { it.scheduledHabits }
            val totalDone = bars.sumOf { it.completedHabits }
            val totalTodos = bars.sumOf { it.completedTodos }
            val pct = if (totalScheduled == 0) 0 else ((totalDone.toFloat() / totalScheduled) * 100f).roundToInt().coerceIn(0, 100)
            return Triple(bars, pct, totalDone to totalTodos)
        }

        val (bars, currentPct, counts) = calcWeekMetrics(weekStart)
        val (_, prevPct, _) = calcWeekMetrics(weekStart.minusDays(7))
        val delta = currentPct - prevPct

        val perHabitRate = activeHabits.map { habit ->
            val relevantDays = (0..6).map { weekStart.plusDays(it.toLong()) }.filter { it <= today && habit.isScheduledOn(it) }
            val done = relevantDays.count { logsByHabitAndDate["${habit.id}_${it.toIsoString()}"]?.isCompleted == true }
            val pct = if (relevantDays.isEmpty()) 0 else ((done.toFloat() / relevantDays.size) * 100f).roundToInt()
            habit to pct
        }

        val strongest = perHabitRate.maxByOrNull { it.second }?.takeIf { it.second > 0 }
        val needsAttention = perHabitRate
            .filter { it.first.id != strongest?.first?.id }
            .minByOrNull { it.second }

        return WeeklyReviewSummary(
            weekStart = weekStart,
            weekKey = weekStart.isoWeekKey(),
            dailyBars = bars,
            weeklyCompletionPercent = currentPct,
            previousWeekDeltaPercent = delta,
            totalHabitsCompleted = counts.first,
            totalTodosCompleted = counts.second,
            strongestHabit = strongest,
            needsAttentionHabit = needsAttention,
        )
    }

    fun millisToLocalDate(millis: Long): KalaDate {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
        return KalaDate.of(
            cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH) + 1,
            cal.get(java.util.Calendar.DAY_OF_MONTH),
        )
    }
}
