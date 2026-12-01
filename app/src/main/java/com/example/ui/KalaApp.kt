package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.GoogleAuthManager
import com.example.domain.Habit
import com.example.domain.HabitTemplates
import com.example.notifications.FormaAlarmScheduler
import com.example.notifications.FormaNotificationHelper
import com.example.ui.screens.DataSyncScreen
import com.example.ui.screens.HabitDetailSheet
import com.example.ui.screens.HabitEditorSheet
import com.example.ui.screens.HabitsManagerScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.KalaTheme
import com.example.ui.theme.KalaThemeTokens
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

enum class KalaTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    TODAY("today", "Hari Ini", Icons.Rounded.Today, Icons.Outlined.Today),
    INSIGHTS("insights", "Wawasan", Icons.Rounded.Insights, Icons.Outlined.Insights),
    HABITS("habits", "Kebiasaan", Icons.Rounded.GridView, Icons.Outlined.GridView),
    DATA("data", "Setelan", Icons.Rounded.Tune, Icons.Outlined.Tune),
}

@Composable
fun KalaApp(
    viewModel: KalaViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(KalaTab.TODAY) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    var showEditorSheet by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var detailHabitId by remember { mutableStateOf<String?>(null) }

    // Silent background sign-in for returning Google-linked users; local-first app stays immediately usable either way
    LaunchedEffect(Unit) {
        val credentialManager = CredentialManager.create(context)
        GoogleAuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
        )
    }

    // Bind auth state changes to gated Firestore CloudSyncCoordinator
    DisposableEffect(Unit) {
        val auth = Firebase.auth
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            currentUser = user
            viewModel.onAuthSessionChanged(user?.uid)
        }
        auth.addAuthStateListener(listener)
        viewModel.onAuthSessionChanged(auth.currentUser?.uid)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(uiState.isLoaded, uiState.reminderSettings) {
        if (uiState.isLoaded) {
            FormaNotificationHelper.ensureChannel(context.applicationContext)
            FormaAlarmScheduler.rescheduleAll(context.applicationContext, uiState.reminderSettings)
        }
    }

    if (currentTab != KalaTab.TODAY) {
        BackHandler {
            currentTab = KalaTab.TODAY
        }
    }

    KalaTheme(themePreference = uiState.themePreference) {
        val tokens = KalaThemeTokens.colors

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                floatingActionButton = {
                    if (currentTab == KalaTab.TODAY || currentTab == KalaTab.HABITS) {
                        FloatingActionButton(
                            onClick = {
                                editingHabit = null
                                showEditorSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                            modifier = Modifier.testTag("fab_add_habit"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Buat kebiasaan baru")
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                        ) {
                            KalaTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            Spacer(Modifier.weight(0.15f))
                            KalaTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.route}"),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                        VerticalDivider(thickness = 1.dp, color = tokens.hairlineBorder)
                    }

                    when (currentTab) {
                        KalaTab.TODAY -> TodayScreen(
                            uiState = uiState,
                            onSelectDate = viewModel::selectDate,
                            onJumpToToday = viewModel::jumpToToday,
                            onSetFilter = viewModel::setTodayFilter,
                            onToggleHabit = viewModel::toggleHabit,
                            onStepHabitProgress = viewModel::stepHabitProgress,
                            onOpenHabitDetail = { habit -> detailHabitId = habit.id },
                            onOpenCreateHabit = {
                                editingHabit = null
                                showEditorSheet = true
                            },
                            onApplyStarterTemplates = { viewModel.addTemplateHabits(HabitTemplates.curated) },
                            onAddTodo = viewModel::addTodo,
                            onToggleTodo = viewModel::toggleTodo,
                            onMoveTodoNextDay = viewModel::moveTodoToNextDay,
                            onDeleteTodo = viewModel::deleteTodo,
                            onCarryOverYesterdayTodos = viewModel::carryOverYesterdayTodos,
                            onDismissCarryOver = viewModel::dismissCarryOverBanner,
                            onOpenSyncTab = { currentTab = KalaTab.DATA },
                            onDismissNotificationBanner = viewModel::dismissNotificationBanner,
                            onNotificationPermissionGranted = { viewModel.rescheduleReminders(context) },
                        )

                        KalaTab.INSIGHTS -> InsightsScreen(
                            uiState = uiState,
                            onShiftReviewWeek = viewModel::shiftReviewWeek,
                            onSaveWeeklyReview = viewModel::saveWeeklyReview,
                        )

                        KalaTab.HABITS -> HabitsManagerScreen(
                            uiState = uiState,
                            onOpenCreateHabit = {
                                editingHabit = null
                                showEditorSheet = true
                            },
                            onEditHabit = { habit ->
                                editingHabit = habit
                                showEditorSheet = true
                            },
                            onOpenHabitDetail = { habit -> detailHabitId = habit.id },
                            onSetArchived = viewModel::setHabitArchived,
                            onDeleteHabit = viewModel::deleteHabit,
                            onAddTemplate = { tpl -> viewModel.addTemplateHabits(listOf(tpl)) },
                        )

                        KalaTab.DATA -> DataSyncScreen(
                            uiState = uiState,
                            currentUser = currentUser,
                            onSyncNow = viewModel::syncNow,
                            onBeforeSignOut = { viewModel.stopCloudSyncForSignOut() },
                            onAuthSuccess = {
                                val user = Firebase.auth.currentUser
                                currentUser = user
                                viewModel.onAuthSessionChanged(user?.uid)
                            },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                            onSelectTheme = viewModel::setThemePreference,
                            onUpdateReminderSettings = { transform ->
                                viewModel.updateReminderSettings(context, transform)
                            },
                            onSendTestNotification = {
                                viewModel.sendTestNotification(context)
                            },
                        )
                    }
                }
            }

            // Habit Create/Edit Modal Sheet
            if (showEditorSheet) {
                HabitEditorSheet(
                    initialHabit = editingHabit,
                    onDismiss = { showEditorSheet = false },
                    onSave = { habit ->
                        viewModel.saveHabit(habit)
                        showEditorSheet = false
                    },
                )
            }

            // Habit Detail Modal Sheet
            val detailHabit = detailHabitId?.let { id ->
                (uiState.activeHabits + uiState.archivedHabits).firstOrNull { it.id == id }
            }
            if (detailHabit != null) {
                val streak = uiState.habitStreaks[detailHabit.id]
                    ?: com.example.domain.HabitStreakInfo(detailHabit.id, 0, 0, 0, 0, 0)
                HabitDetailSheet(
                    habit = detailHabit,
                    streakInfo = streak,
                    selectedDate = uiState.selectedDate,
                    logsByHabitAndDate = uiState.logsByHabitAndDate,
                    onSaveNote = { note ->
                        viewModel.updateHabitNote(detailHabit, uiState.selectedDate.toIsoString(), note)
                    },
                    onEdit = {
                        detailHabitId = null
                        editingHabit = detailHabit
                        showEditorSheet = true
                    },
                    onArchiveToggle = {
                        viewModel.setHabitArchived(detailHabit.id, !detailHabit.isArchived)
                        detailHabitId = null
                    },
                    onDelete = {
                        viewModel.deleteHabit(detailHabit.id)
                        detailHabitId = null
                    },
                    onDismiss = { detailHabitId = null },
                )
            }
        }
    }
}
