package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.DailyTodoEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.KalaDao
import com.example.data.local.KalaDatabase
import com.example.data.local.ReminderSettings
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.WeeklyReviewEntity
import com.example.data.local.WidgetGlassStyle
import com.example.data.remote.FirestoreSyncDataSource
import com.example.widgets.FormaWidgetUpdater
import com.example.domain.DailyTodo
import com.example.domain.Habit
import com.example.domain.HabitLog
import com.example.domain.HabitTemplate
import com.example.domain.KalaDate
import com.example.domain.TodoPriority
import com.example.domain.WeeklyReview
import com.example.ui.theme.ThemePreference
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

sealed interface SyncState {
    data object LocalOnly : SyncState
    data object Syncing : SyncState
    data class Synced(val lastSyncedMillis: Long?) : SyncState
    data class Error(val message: String) : SyncState
}

class HabitTrackerRepository(
    private val dao: KalaDao,
    private val prefs: UserPreferencesDataStore,
    private val remote: FirestoreSyncDataSource,
    private val appContext: Context? = null,
) {
    constructor(context: Context) : this(
        dao = KalaDatabase.getInstance(context).kalaDao(),
        prefs = UserPreferencesDataStore(context),
        remote = FirestoreSyncDataSource(context),
        appContext = context.applicationContext,
    )

    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()
    private var activeSyncJob: Job? = null
    private var activeUid: String? = null

    private val _syncState = MutableStateFlow<SyncState>(SyncState.LocalOnly)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    val habits: Flow<List<Habit>> = dao.observeAllHabits().map { list -> list.map { it.toDomain() } }
    val habitLogs: Flow<List<HabitLog>> = dao.observeAllHabitLogs().map { list -> list.map { it.toDomain() } }
    val todos: Flow<List<DailyTodo>> = dao.observeAllTodos().map { list -> list.map { it.toDomain() } }
    val weeklyReviews: Flow<List<WeeklyReview>> = dao.observeAllWeeklyReviews().map { list -> list.map { it.toDomain() } }

    val themePreference: Flow<ThemePreference> = prefs.themePreference
    val lastSyncMillis: Flow<Long?> = prefs.lastSyncMillis
    val lastDismissedCarryOverDate: Flow<String?> = prefs.lastDismissedCarryOverDate
    val reminderSettings: Flow<ReminderSettings> = prefs.reminderSettings
    val widgetGlassStyle: Flow<WidgetGlassStyle> = prefs.widgetGlassStyle
    val defaultFocusHabitId: Flow<String?> = prefs.defaultFocusHabitId

    fun onAuthSessionChanged(uid: String?) {
        if (uid.isNullOrBlank()) {
            stopCloudSync()
            _syncState.value = SyncState.LocalOnly
            return
        }
        if (activeUid == uid && activeSyncJob?.isActive == true) return
        startCloudSync(uid)
    }

    fun stopCloudSync() {
        activeSyncJob?.cancel()
        activeSyncJob = null
        activeUid = null
        if (Firebase.auth.currentUser == null) {
            _syncState.value = SyncState.LocalOnly
        }
    }

    private fun startCloudSync(uid: String) {
        activeSyncJob?.cancel()
        activeUid = uid
        _syncState.value = SyncState.Syncing

        activeSyncJob = repoScope.launch {
            pushPendingChanges(uid)

            launch {
                remote.observeHabits(uid)
                    .catch { err -> handleStreamFailure(err) }
                    .collect { remoteHabits ->
                        mergeRemoteHabits(remoteHabits)
                        markSynced()
                    }
            }
            launch {
                remote.observeHabitLogs(uid)
                    .catch { err -> handleStreamFailure(err) }
                    .collect { remoteLogs ->
                        mergeRemoteHabitLogs(remoteLogs)
                        markSynced()
                    }
            }
            launch {
                remote.observeTodos(uid)
                    .catch { err -> handleStreamFailure(err) }
                    .collect { remoteTodos ->
                        mergeRemoteTodos(remoteTodos)
                        markSynced()
                    }
            }
            launch {
                remote.observeWeeklyReviews(uid)
                    .catch { err -> handleStreamFailure(err) }
                    .collect { remoteReviews ->
                        mergeRemoteWeeklyReviews(remoteReviews)
                        markSynced()
                    }
            }
        }
    }

    private fun handleStreamFailure(err: Throwable) {
        if (err is CancellationException) throw err
        Log.w("KalaSync", "Cloud stream error", err)
        _syncState.value = SyncState.Error(err.localizedMessage ?: "Sinkronisasi awan terganggu")
    }

    private suspend fun markSynced() {
        val now = System.currentTimeMillis()
        prefs.setLastSyncMillis(now)
        _syncState.value = SyncState.Synced(now)
    }

    suspend fun syncNow(): Result<Unit> {
        val uid = Firebase.auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            _syncState.value = SyncState.LocalOnly
            return Result.failure(IllegalStateException("Masuk dengan akun Google terlebih dahulu."))
        }
        return pushPendingChanges(uid)
    }

    private suspend fun pushPendingChanges(uid: String): Result<Unit> = syncMutex.withLock {
        if (Firebase.auth.currentUser?.uid != uid) return Result.success(Unit)
        _syncState.value = SyncState.Syncing
        var firstError: Throwable? = null

        dao.getPendingSyncHabits().forEach { entity ->
            val res = remote.pushHabit(uid, entity)
            if (res.isSuccess) {
                dao.upsertHabit(entity.copy(pendingSync = false, remoteKnown = true))
            } else if (firstError == null) {
                firstError = res.exceptionOrNull()
            }
        }

        dao.getPendingSyncHabitLogs().forEach { entity ->
            val res = remote.pushHabitLog(uid, entity)
            if (res.isSuccess) {
                dao.upsertHabitLog(entity.copy(pendingSync = false, remoteKnown = true))
            } else if (firstError == null) {
                firstError = res.exceptionOrNull()
            }
        }

        dao.getPendingSyncTodos().forEach { entity ->
            val res = remote.pushTodo(uid, entity)
            if (res.isSuccess) {
                dao.upsertTodo(entity.copy(pendingSync = false, remoteKnown = true))
            } else if (firstError == null) {
                firstError = res.exceptionOrNull()
            }
        }

        dao.getPendingSyncWeeklyReviews().forEach { entity ->
            val res = remote.pushWeeklyReview(uid, entity)
            if (res.isSuccess) {
                dao.upsertWeeklyReview(entity.copy(pendingSync = false, remoteKnown = true))
            } else if (firstError == null) {
                firstError = res.exceptionOrNull()
            }
        }

        val err = firstError
        return if (err == null) {
            markSynced()
            Result.success(Unit)
        } else {
            _syncState.value = SyncState.Error(err.localizedMessage ?: "Sebagian data belum tersinkron.")
            Result.failure(err)
        }
    }

    private suspend fun mergeRemoteHabits(remoteList: List<HabitEntity>) {
        if (remoteList.isEmpty()) return
        val localMap = dao.getAllHabitsRaw().associateBy { it.id }
        val toSave = mutableListOf<HabitEntity>()
        remoteList.forEach { remoteItem ->
            val local = localMap[remoteItem.id]
            if (local == null) {
                toSave.add(remoteItem)
            } else if (!local.pendingSync || remoteItem.updatedAtMillis >= local.updatedAtMillis) {
                toSave.add(remoteItem)
            } else if (!local.remoteKnown) {
                toSave.add(local.copy(remoteKnown = true))
            }
        }
        if (toSave.isNotEmpty()) {
            dao.upsertHabits(toSave)
            notifyWidgetsChanged()
        }
    }

    private suspend fun mergeRemoteHabitLogs(remoteList: List<HabitLogEntity>) {
        if (remoteList.isEmpty()) return
        val localMap = dao.getAllHabitLogsRaw().associateBy { it.id }
        val toSave = mutableListOf<HabitLogEntity>()
        remoteList.forEach { remoteItem ->
            val local = localMap[remoteItem.id]
            if (local == null) {
                toSave.add(remoteItem)
            } else if (!local.pendingSync || remoteItem.updatedAtMillis >= local.updatedAtMillis) {
                toSave.add(remoteItem)
            } else if (!local.remoteKnown) {
                toSave.add(local.copy(remoteKnown = true))
            }
        }
        if (toSave.isNotEmpty()) {
            dao.upsertHabitLogs(toSave)
            notifyWidgetsChanged()
        }
    }

    private suspend fun mergeRemoteTodos(remoteList: List<DailyTodoEntity>) {
        if (remoteList.isEmpty()) return
        val localMap = dao.getAllTodosRaw().associateBy { it.id }
        val toSave = mutableListOf<DailyTodoEntity>()
        remoteList.forEach { remoteItem ->
            val local = localMap[remoteItem.id]
            if (local == null) {
                toSave.add(remoteItem)
            } else if (!local.pendingSync || remoteItem.updatedAtMillis >= local.updatedAtMillis) {
                toSave.add(remoteItem)
            } else if (!local.remoteKnown) {
                toSave.add(local.copy(remoteKnown = true))
            }
        }
        if (toSave.isNotEmpty()) {
            dao.upsertTodos(toSave)
            notifyWidgetsChanged()
        }
    }

    private suspend fun mergeRemoteWeeklyReviews(remoteList: List<WeeklyReviewEntity>) {
        if (remoteList.isEmpty()) return
        val localMap = dao.getAllWeeklyReviewsRaw().associateBy { it.weekKey }
        val toSave = mutableListOf<WeeklyReviewEntity>()
        remoteList.forEach { remoteItem ->
            val local = localMap[remoteItem.weekKey]
            if (local == null) {
                toSave.add(remoteItem)
            } else if (!local.pendingSync || remoteItem.updatedAtMillis >= local.updatedAtMillis) {
                toSave.add(remoteItem)
            } else if (!local.remoteKnown) {
                toSave.add(local.copy(remoteKnown = true))
            }
        }
        if (toSave.isNotEmpty()) dao.upsertWeeklyReviews(toSave)
    }

    // --- Local-First Mutations (instant Room write + optional non-blocking cloud push) ---

    suspend fun saveHabit(habit: Habit) {
        val now = System.currentTimeMillis()
        val existing = dao.getHabitById(habit.id)
        val entity = HabitEntity.fromDomain(
            habit = habit.copy(
                createdAtMillis = existing?.createdAtMillis ?: habit.createdAtMillis,
                updatedAtMillis = now,
            ),
            deletedAtMillis = null,
            pendingSync = true,
            remoteKnown = existing?.remoteKnown ?: false,
        )
        dao.upsertHabit(entity)
        notifyWidgetsChanged()
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun setHabitArchived(habitId: String, archived: Boolean) {
        val existing = dao.getHabitById(habitId) ?: return
        dao.upsertHabit(
            existing.copy(
                isArchived = archived,
                updatedAtMillis = System.currentTimeMillis(),
                pendingSync = true,
            )
        )
        notifyWidgetsChanged()
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun deleteHabit(habitId: String) {
        val existing = dao.getHabitById(habitId) ?: return
        val now = System.currentTimeMillis()
        dao.upsertHabit(
            existing.copy(
                deletedAtMillis = now,
                updatedAtMillis = now,
                pendingSync = true,
            )
        )
        notifyWidgetsChanged()
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun toggleOrUpdateHabitProgress(
        habit: Habit,
        dateKey: String,
        newProgress: Int? = null,
        note: String? = null,
        notifyWidgets: Boolean = true,
    ) {
        val logId = "${habit.id}_$dateKey"
        val existing = dao.getHabitLogById(logId)
        val target = habit.targetValue.coerceAtLeast(1)
        val resolvedProgress = when {
            newProgress != null -> newProgress.coerceIn(0, 10000)
            existing == null -> target
            existing.isCompleted -> 0
            else -> target
        }
        val completed = resolvedProgress >= target
        val entity = HabitLogEntity(
            id = logId,
            habitId = habit.id,
            dateKey = dateKey,
            progressValue = resolvedProgress,
            isCompleted = completed,
            note = note ?: existing?.note.orEmpty(),
            updatedAtMillis = System.currentTimeMillis(),
            pendingSync = true,
            remoteKnown = existing?.remoteKnown ?: false,
        )
        dao.upsertHabitLog(entity)
        if (notifyWidgets) notifyWidgetsChanged()
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun updateHabitLogNote(habit: Habit, dateKey: String, note: String) {
        val logId = "${habit.id}_$dateKey"
        val existing = dao.getHabitLogById(logId)
        val entity = HabitLogEntity(
            id = logId,
            habitId = habit.id,
            dateKey = dateKey,
            progressValue = existing?.progressValue ?: 0,
            isCompleted = existing?.isCompleted ?: false,
            note = note.trim().take(400),
            updatedAtMillis = System.currentTimeMillis(),
            pendingSync = true,
            remoteKnown = existing?.remoteKnown ?: false,
        )
        dao.upsertHabitLog(entity)
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun addTodo(title: String, dateKey: String, priority: TodoPriority, note: String = "") {
        val cleanTitle = title.trim().take(160)
        if (cleanTitle.isEmpty()) return
        val now = System.currentTimeMillis()
        val entity = DailyTodoEntity(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            dateKey = dateKey,
            priority = priority.name,
            isCompleted = false,
            note = note.trim().take(400),
            completedAtMillis = null,
            createdAtMillis = now,
            updatedAtMillis = now,
            deletedAtMillis = null,
            pendingSync = true,
            remoteKnown = false,
        )
        dao.upsertTodo(entity)
        notifyWidgetsChanged()
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun toggleTodoCompleted(todoId: String, notifyWidgets: Boolean = true) {
        val existing = dao.getTodoById(todoId) ?: return
        val now = System.currentTimeMillis()
        val nextCompleted = !existing.isCompleted
        dao.upsertTodo(
            existing.copy(
                isCompleted = nextCompleted,
                completedAtMillis = if (nextCompleted) now else null,
                updatedAtMillis = now,
                pendingSync = true,
            )
        )
        if (notifyWidgets) notifyWidgetsChanged()
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun moveTodoToDate(todoId: String, targetDateKey: String) {
        val existing = dao.getTodoById(todoId) ?: return
        dao.upsertTodo(
            existing.copy(
                dateKey = targetDateKey,
                updatedAtMillis = System.currentTimeMillis(),
                pendingSync = true,
            )
        )
        notifyWidgetsChanged()
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun carryOverTodos(todoIds: List<String>, targetDateKey: String) {
        val now = System.currentTimeMillis()
        val updated = todoIds.mapNotNull { id ->
            dao.getTodoById(id)?.copy(
                dateKey = targetDateKey,
                updatedAtMillis = now,
                pendingSync = true,
            )
        }
        if (updated.isNotEmpty()) {
            dao.upsertTodos(updated)
            notifyWidgetsChanged()
            triggerBackgroundPushIfSignedIn()
        }
    }

    suspend fun deleteTodo(todoId: String) {
        val existing = dao.getTodoById(todoId) ?: return
        val now = System.currentTimeMillis()
        dao.upsertTodo(
            existing.copy(
                deletedAtMillis = now,
                updatedAtMillis = now,
                pendingSync = true,
            )
        )
        notifyWidgetsChanged()
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun saveWeeklyReview(weekKey: String, reflectionNote: String, moodRating: Int) {
        val existing = dao.getWeeklyReview(weekKey)
        val entity = WeeklyReviewEntity(
            weekKey = weekKey,
            reflectionNote = reflectionNote.trim().take(1000),
            moodRating = moodRating.coerceIn(0, 5),
            updatedAtMillis = System.currentTimeMillis(),
            pendingSync = true,
            remoteKnown = existing?.remoteKnown ?: false,
        )
        dao.upsertWeeklyReview(entity)
        triggerBackgroundPushIfSignedIn()
    }

    suspend fun addTemplateHabits(templates: List<HabitTemplate>) {
        val now = System.currentTimeMillis()
        val existingCount = dao.getAllHabitsRaw().size
        val entities = templates.mapIndexed { idx, tpl ->
            HabitEntity(
                id = UUID.randomUUID().toString(),
                title = tpl.title,
                description = tpl.description,
                category = tpl.category,
                iconKey = tpl.iconKey,
                colorKey = tpl.colorKey,
                timeOfDay = tpl.timeOfDay.name,
                scheduleType = tpl.scheduleType.name,
                scheduledDaysMask = tpl.scheduledDaysMask,
                weeklyTargetCount = tpl.weeklyTargetCount,
                targetValue = tpl.targetValue,
                unitLabel = tpl.unitLabel,
                isArchived = false,
                sortOrder = existingCount + idx,
                createdAtMillis = now,
                updatedAtMillis = now,
                deletedAtMillis = null,
                pendingSync = true,
                remoteKnown = false,
            )
        }
        if (entities.isNotEmpty()) {
            dao.upsertHabits(entities)
            notifyWidgetsChanged()
            triggerBackgroundPushIfSignedIn()
        }
    }

    suspend fun setThemePreference(preference: ThemePreference) = prefs.setThemePreference(preference)

    suspend fun dismissCarryOverBanner(dateKey: String = KalaDate.today().toIsoString()) =
        prefs.dismissCarryOverBannerForDate(dateKey)

    suspend fun updateReminderSettings(transform: (ReminderSettings) -> ReminderSettings) {
        prefs.updateReminderSettings(transform)
    }

    suspend fun dismissNotificationBanner() {
        prefs.updateReminderSettings { it.copy(permissionBannerDismissed = true) }
    }

    suspend fun setWidgetGlassStyle(style: WidgetGlassStyle) {
        prefs.setWidgetGlassStyle(style)
        notifyWidgetsChanged()
    }

    suspend fun setDefaultFocusHabitId(habitId: String?) {
        prefs.setDefaultFocusHabitId(habitId)
        notifyWidgetsChanged()
    }

    private fun notifyWidgetsChanged() {
        appContext?.let { FormaWidgetUpdater.refreshAllAsync(it) }
    }

    private fun triggerBackgroundPushIfSignedIn() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        repoScope.launch {
            pushPendingChanges(uid)
        }
    }
}
