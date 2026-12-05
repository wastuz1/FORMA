package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ReminderSettings
import com.example.data.local.WidgetGlassStyle
import com.example.data.repository.HabitTrackerRepository
import com.example.data.repository.SyncState
import com.example.domain.ConsistencyBreakdown
import com.example.domain.DailyTodo
import com.example.domain.Habit
import com.example.domain.HabitLog
import com.example.domain.HabitStreakInfo
import com.example.domain.HabitTemplate
import com.example.domain.HeatmapDay
import com.example.domain.KalaDate
import com.example.domain.MonthlyHeatmapData
import com.example.domain.StreakEngine
import com.example.domain.TodoPriority
import com.example.domain.WeeklyReview
import com.example.domain.WeeklyReviewSummary
import com.example.notifications.FormaAlarmScheduler
import com.example.notifications.FormaNotificationHelper
import com.example.notifications.ReminderSlot
import com.example.ui.theme.ThemePreference
import com.example.widgets.FormaWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HabitFilter(val label: String) {
    ALL("Semua"),
    REMAINING("Belum"),
    COMPLETED("Selesai"),
}

enum class HeatmapMode(val label: String) {
    MONTHLY("Bulanan"),
    ANNUAL("Tahunan"),
}

data class HabitWithLog(
    val habit: Habit,
    val log: HabitLog?,
    val streak: HabitStreakInfo,
) {
    val progressValue: Int get() = log?.progressValue ?: 0
    val isCompleted: Boolean get() = log?.isCompleted ?: false
}

data class DayStripItem(
    val date: KalaDate,
    val completedCount: Int,
    val scheduledCount: Int,
) {
    val ratio: Float
        get() = if (scheduledCount == 0) 0f else (completedCount.toFloat() / scheduledCount).coerceIn(0f, 1f)
}

data class KalaUiState(
    val isLoaded: Boolean = false,
    val today: KalaDate = KalaDate.today(),
    val selectedDate: KalaDate = KalaDate.today(),
    val weekDays: List<DayStripItem> = emptyList(),
    val activeHabits: List<Habit> = emptyList(),
    val archivedHabits: List<Habit> = emptyList(),
    val scheduledHabitsForSelectedDate: List<HabitWithLog> = emptyList(),
    val todosForSelectedDate: List<DailyTodo> = emptyList(),
    val unfinishedYesterdayTodos: List<DailyTodo> = emptyList(),
    val habitStreaks: Map<String, HabitStreakInfo> = emptyMap(),
    val logsByHabitAndDate: Map<String, HabitLog> = emptyMap(),
    val consistencyBreakdown: ConsistencyBreakdown = ConsistencyBreakdown(0, 0, 0, 0, 0, 0, 0),
    val heatmapDays: List<HeatmapDay> = emptyList(),
    val heatmapMode: HeatmapMode = HeatmapMode.MONTHLY,
    val heatmapYear: Int = KalaDate.today().year,
    val heatmapMonth: Int = KalaDate.today().month,
    val heatmapFilterHabitId: String? = null,
    val monthlyHeatmap: MonthlyHeatmapData = MonthlyHeatmapData(
        year = KalaDate.today().year,
        month = KalaDate.today().month,
        title = KalaDate.today().formatMonthYearIndonesian(),
        cells = emptyList(),
        activeDaysCount = 0,
        totalCompletionsCount = 0,
        scheduledDaysCount = 0,
        completionRatePercent = 0,
    ),
    val weeklyReviewSummary: WeeklyReviewSummary = WeeklyReviewSummary(
        weekStart = KalaDate.today().startOfWeek(),
        weekKey = KalaDate.today().isoWeekKey(),
        dailyBars = emptyList(),
        weeklyCompletionPercent = 0,
        previousWeekDeltaPercent = 0,
        totalHabitsCompleted = 0,
        totalTodosCompleted = 0,
        strongestHabit = null,
        needsAttentionHabit = null,
    ),
    val activeWeeklyReview: WeeklyReview? = null,
    val todayFilter: HabitFilter = HabitFilter.ALL,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val syncState: SyncState = SyncState.LocalOnly,
    val lastSyncMillis: Long? = null,
    val totalLogCount: Int = 0,
    val totalTodoCount: Int = 0,
    val reminderSettings: ReminderSettings = ReminderSettings(),
    val widgetGlassStyle: WidgetGlassStyle = WidgetGlassStyle.CLEAR,
    val defaultFocusHabitId: String? = null,
)

class KalaViewModel(
    private val repository: HabitTrackerRepository,
) : ViewModel() {

    private val selectedDate = MutableStateFlow(KalaDate.today())
    private val selectedReviewWeekStart = MutableStateFlow(KalaDate.today().startOfWeek())
    private val todayFilter = MutableStateFlow(HabitFilter.ALL)
    private val heatmapMode = MutableStateFlow(HeatmapMode.MONTHLY)
    private val heatmapYearMonth = MutableStateFlow(KalaDate.today().let { it.year to it.month })
    private val heatmapFilterHabitId = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private data class CoreInputs(
        val habits: List<Habit>,
        val logs: List<HabitLog>,
        val todos: List<DailyTodo>,
        val reviews: List<WeeklyReview>,
    )

    private data class UiControls(
        val selectedDate: KalaDate,
        val reviewWeekStart: KalaDate,
        val filter: HabitFilter,
        val themePreference: ThemePreference,
        val syncState: SyncState,
        val lastSyncMillis: Long?,
        val dismissedCarryOverDate: String?,
        val reminderSettings: ReminderSettings,
        val widgetGlassStyle: WidgetGlassStyle,
        val defaultFocusHabitId: String?,
        val heatmapMode: HeatmapMode,
        val heatmapYearMonth: Pair<Int, Int>,
        val heatmapFilterHabitId: String?,
    )

    private val coreInputsFlow = combine(
        repository.habits,
        repository.habitLogs,
        repository.todos,
        repository.weeklyReviews,
    ) { habits, logs, todos, reviews ->
        CoreInputs(habits, logs, todos, reviews)
    }

    @Suppress("UNCHECKED_CAST")
    private val uiControlsFlow = combine(
        selectedDate,
        selectedReviewWeekStart,
        todayFilter,
        repository.themePreference,
        repository.syncState,
        repository.lastSyncMillis,
        repository.lastDismissedCarryOverDate,
        repository.reminderSettings,
        repository.widgetGlassStyle,
        repository.defaultFocusHabitId,
        heatmapMode,
        heatmapYearMonth,
        heatmapFilterHabitId,
    ) { values ->
        UiControls(
            selectedDate = values[0] as KalaDate,
            reviewWeekStart = values[1] as KalaDate,
            filter = values[2] as HabitFilter,
            themePreference = values[3] as ThemePreference,
            syncState = values[4] as SyncState,
            lastSyncMillis = values[5] as Long?,
            dismissedCarryOverDate = values[6] as String?,
            reminderSettings = values[7] as ReminderSettings,
            widgetGlassStyle = values[8] as WidgetGlassStyle,
            defaultFocusHabitId = values[9] as String?,
            heatmapMode = values[10] as HeatmapMode,
            heatmapYearMonth = values[11] as Pair<Int, Int>,
            heatmapFilterHabitId = values[12] as String?,
        )
    }

    val uiState: StateFlow<KalaUiState> = combine(coreInputsFlow, uiControlsFlow) { data, ctrl ->
        val today = KalaDate.today()
        val selDate = ctrl.selectedDate
        val selDateKey = selDate.toIsoString()

        val activeHabits = data.habits.filter { !it.isArchived }
        val archivedHabits = data.habits.filter { it.isArchived }
        val logsMap = data.logs.associateBy { "${it.habitId}_${it.dateKey}" }

        val streaksMap = data.habits.associate { habit ->
            habit.id to StreakEngine.calculateHabitStreak(habit, logsMap, today)
        }

        val scheduledForDate = activeHabits
            .filter { it.isScheduledOn(selDate) }
            .sortedWith(compareBy({ it.timeOfDay.sortRank }, { it.sortOrder }, { it.createdAtMillis }))
            .map { habit ->
                HabitWithLog(
                    habit = habit,
                    log = logsMap["${habit.id}_$selDateKey"],
                    streak = streaksMap[habit.id] ?: HabitStreakInfo(habit.id, 0, 0, 0, 0, 0),
                )
            }

        val weekStrip = selDate.weekDays().map { day ->
            val dayKey = day.toIsoString()
            val scheduled = activeHabits.filter { it.isScheduledOn(day) }
            val done = scheduled.count { logsMap["${it.id}_$dayKey"]?.isCompleted == true }
            DayStripItem(
                date = day,
                completedCount = done,
                scheduledCount = scheduled.size,
            )
        }

        val todosForDate = data.todos.filter { it.dateKey == selDateKey }
        val yesterdayKey = today.minusDays(1).toIsoString()
        val showCarryOver = selDate == today && ctrl.dismissedCarryOverDate != today.toIsoString()
        val yesterdayUnfinished = if (showCarryOver) {
            data.todos.filter { it.dateKey == yesterdayKey && !it.isCompleted }
        } else {
            emptyList()
        }

        val resolvedFilterHabit = ctrl.heatmapFilterHabitId?.let { id ->
            activeHabits.firstOrNull { it.id == id }
        }
        val (hmYear, hmMonth) = ctrl.heatmapYearMonth
        val breakdown = StreakEngine.calculateConsistencyBreakdown(activeHabits, logsMap, data.todos, today)
        val heatmap = StreakEngine.buildAnnualHeatmap(
            activeHabits = activeHabits,
            logsByHabitAndDate = logsMap,
            todos = data.todos,
            today = today,
            filterHabit = resolvedFilterHabit,
        )
        val monthlyHeatmap = StreakEngine.buildMonthlyHeatmap(
            year = hmYear,
            month = hmMonth,
            activeHabits = activeHabits,
            logsByHabitAndDate = logsMap,
            todos = data.todos,
            today = today,
            filterHabit = resolvedFilterHabit,
        )
        val weeklySummary = StreakEngine.buildWeeklyReviewSummary(
            weekStart = ctrl.reviewWeekStart,
            activeHabits = activeHabits,
            logsByHabitAndDate = logsMap,
            todos = data.todos,
            today = today,
        )
        val activeReview = data.reviews.firstOrNull { it.weekKey == weeklySummary.weekKey }

        KalaUiState(
            isLoaded = true,
            today = today,
            selectedDate = selDate,
            weekDays = weekStrip,
            activeHabits = activeHabits,
            archivedHabits = archivedHabits,
            scheduledHabitsForSelectedDate = scheduledForDate,
            todosForSelectedDate = todosForDate,
            unfinishedYesterdayTodos = yesterdayUnfinished,
            habitStreaks = streaksMap,
            logsByHabitAndDate = logsMap,
            consistencyBreakdown = breakdown,
            heatmapDays = heatmap,
            heatmapMode = ctrl.heatmapMode,
            heatmapYear = hmYear,
            heatmapMonth = hmMonth,
            heatmapFilterHabitId = resolvedFilterHabit?.id,
            monthlyHeatmap = monthlyHeatmap,
            weeklyReviewSummary = weeklySummary,
            activeWeeklyReview = activeReview,
            todayFilter = ctrl.filter,
            themePreference = ctrl.themePreference,
            syncState = ctrl.syncState,
            lastSyncMillis = ctrl.lastSyncMillis,
            totalLogCount = data.logs.count { it.isCompleted },
            totalTodoCount = data.todos.size,
            reminderSettings = ctrl.reminderSettings,
            widgetGlassStyle = ctrl.widgetGlassStyle,
            defaultFocusHabitId = ctrl.defaultFocusHabitId,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = KalaUiState(),
        )

    fun selectDate(date: KalaDate) {
        selectedDate.value = date
    }

    fun jumpToToday() {
        selectedDate.value = KalaDate.today()
    }

    fun setTodayFilter(filter: HabitFilter) {
        todayFilter.value = filter
    }

    fun setHeatmapMode(mode: HeatmapMode) {
        heatmapMode.value = mode
    }

    fun shiftHeatmapMonth(deltaMonths: Int) {
        val (curYear, curMonth) = heatmapYearMonth.value
        val (nextYear, nextMonth) = KalaDate.shiftMonth(curYear, curMonth, deltaMonths)
        val today = KalaDate.today()
        val nextScore = nextYear * 12 + nextMonth
        val todayScore = today.year * 12 + today.month
        if (nextScore <= todayScore) {
            heatmapYearMonth.value = nextYear to nextMonth
        }
    }

    fun setHeatmapFilterHabitId(habitId: String?) {
        heatmapFilterHabitId.value = habitId
    }

    fun toggleHabit(habit: Habit) {
        val dateKey = selectedDate.value.toIsoString()
        viewModelScope.launch {
            repository.toggleOrUpdateHabitProgress(habit, dateKey)
        }
    }

    fun stepHabitProgress(habit: Habit, delta: Int) {
        val dateKey = selectedDate.value.toIsoString()
        val current = uiState.value.logsByHabitAndDate["${habit.id}_$dateKey"]?.progressValue ?: 0
        val next = (current + delta).coerceIn(0, maxOf(habit.targetValue * 3, 100))
        viewModelScope.launch {
            repository.toggleOrUpdateHabitProgress(habit, dateKey, newProgress = next)
        }
    }

    fun updateHabitNote(habit: Habit, dateKey: String, note: String) {
        viewModelScope.launch {
            repository.updateHabitLogNote(habit, dateKey, note)
            _events.tryEmit("Catatan kebiasaan disimpan.")
        }
    }

    fun saveHabit(habit: Habit) {
        viewModelScope.launch {
            repository.saveHabit(habit)
            _events.tryEmit("Kebiasaan disimpan.")
        }
    }

    fun setHabitArchived(habitId: String, archived: Boolean) {
        viewModelScope.launch {
            repository.setHabitArchived(habitId, archived)
            _events.tryEmit(if (archived) "Kebiasaan diarsipkan." else "Kebiasaan diaktifkan kembali.")
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
            _events.tryEmit("Kebiasaan dihapus.")
        }
    }

    fun addTemplateHabits(templates: List<HabitTemplate>) {
        viewModelScope.launch {
            repository.addTemplateHabits(templates)
            _events.tryEmit("${templates.size} kebiasaan ditambahkan.")
        }
    }

    fun addTodo(title: String, priority: TodoPriority) {
        val dateKey = selectedDate.value.toIsoString()
        viewModelScope.launch {
            repository.addTodo(title = title, dateKey = dateKey, priority = priority)
        }
    }

    fun toggleTodo(todoId: String) {
        viewModelScope.launch {
            repository.toggleTodoCompleted(todoId)
        }
    }

    fun moveTodoToNextDay(todoId: String) {
        val nextDateKey = selectedDate.value.plusDays(1).toIsoString()
        viewModelScope.launch {
            repository.moveTodoToDate(todoId, nextDateKey)
            _events.tryEmit("Tugas dipindahkan ke besok.")
        }
    }

    fun carryOverYesterdayTodos() {
        val yesterdayIds = uiState.value.unfinishedYesterdayTodos.map { it.id }
        val todayKey = KalaDate.today().toIsoString()
        viewModelScope.launch {
            repository.carryOverTodos(yesterdayIds, todayKey)
            repository.dismissCarryOverBanner(todayKey)
            _events.tryEmit("${yesterdayIds.size} tugas dipindahkan ke hari ini.")
        }
    }

    fun dismissCarryOverBanner() {
        viewModelScope.launch {
            repository.dismissCarryOverBanner(KalaDate.today().toIsoString())
        }
    }

    fun deleteTodo(todoId: String) {
        viewModelScope.launch {
            repository.deleteTodo(todoId)
        }
    }

    fun shiftReviewWeek(deltaWeeks: Int) {
        val next = selectedReviewWeekStart.value.plusDays(deltaWeeks * 7L)
        val currentWeek = KalaDate.today().startOfWeek()
        if (next <= currentWeek) {
            selectedReviewWeekStart.value = next
        }
    }

    fun saveWeeklyReview(weekKey: String, reflectionNote: String, moodRating: Int) {
        viewModelScope.launch {
            repository.saveWeeklyReview(weekKey, reflectionNote, moodRating)
            _events.tryEmit("Refleksi mingguan tersimpan.")
        }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            repository.setThemePreference(preference)
        }
    }

    fun onAuthSessionChanged(uid: String?) {
        repository.onAuthSessionChanged(uid)
    }

    suspend fun stopCloudSyncForSignOut() {
        repository.stopCloudSync()
    }

    fun syncNow() {
        viewModelScope.launch {
            val result = repository.syncNow()
            if (result.isSuccess) {
                _events.tryEmit("Data tersinkronisasi dengan Google.")
            } else {
                _events.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Gagal menyinkronkan data.")
            }
        }
    }

    fun updateReminderSettings(
        appContext: Context,
        transform: (ReminderSettings) -> ReminderSettings,
    ) {
        val ctx = appContext.applicationContext
        viewModelScope.launch {
            repository.updateReminderSettings(transform)
            val updated = repository.reminderSettings.first()
            FormaNotificationHelper.ensureChannel(ctx)
            FormaAlarmScheduler.rescheduleAll(ctx, updated)
            ReminderSlot.entries.forEach { slot ->
                if (!slot.isEnabled(updated)) {
                    FormaNotificationHelper.cancelSlotNotification(ctx, slot)
                }
            }
        }
    }

    fun rescheduleReminders(appContext: Context) {
        val ctx = appContext.applicationContext
        FormaNotificationHelper.ensureChannel(ctx)
        FormaAlarmScheduler.rescheduleAll(ctx, uiState.value.reminderSettings)
    }

    fun dismissNotificationBanner() {
        viewModelScope.launch {
            repository.dismissNotificationBanner()
        }
    }

    fun sendTestNotification(appContext: Context) {
        val ctx = appContext.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            if (!FormaNotificationHelper.hasNotificationPermission(ctx)) {
                _events.tryEmit("Aktifkan izin notifikasi sistem terlebih dahulu.")
                return@launch
            }
            val posted = FormaNotificationHelper.evaluateAndPostNotification(
                context = ctx,
                slot = ReminderSlot.NIGHT_RECAP,
                forcePreviewIfEmpty = true,
            )
            if (posted) {
                _events.tryEmit("Notifikasi uji coba dikirim ke panel notifikasi.")
            } else {
                _events.tryEmit("Notifikasi tidak dapat ditampilkan pada perangkat ini.")
            }
        }
    }

    fun setWidgetGlassStyle(appContext: Context, style: WidgetGlassStyle) {
        val ctx = appContext.applicationContext
        viewModelScope.launch {
            repository.setWidgetGlassStyle(style)
            FormaWidgetUpdater.refreshAll(ctx)
            _events.tryEmit("Gaya widget ${style.label} diterapkan.")
        }
    }

    fun setDefaultFocusHabitId(appContext: Context, habitId: String?) {
        val ctx = appContext.applicationContext
        viewModelScope.launch {
            repository.setDefaultFocusHabitId(habitId)
            FormaWidgetUpdater.refreshAll(ctx)
            _events.tryEmit("Kebiasaan fokus widget diperbarui.")
        }
    }
}
