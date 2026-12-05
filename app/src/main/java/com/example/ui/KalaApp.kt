package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import com.example.data.remote.GoogleAuthManager
import com.example.domain.Habit
import com.example.domain.HabitTemplates
import com.example.domain.TodoPriority
import com.example.notifications.FormaAlarmScheduler
import com.example.notifications.FormaNotificationHelper
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassFloatingNavBar
import com.example.ui.components.LiquidGlassFloatingNavRail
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
    quickAddRequestSeq: Int = 0,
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
    var showQuickAddTodoDialog by remember { mutableStateOf(false) }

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

    LaunchedEffect(quickAddRequestSeq) {
        if (quickAddRequestSeq > 0) {
            currentTab = KalaTab.TODAY
            viewModel.jumpToToday()
            showQuickAddTodoDialog = true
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

            if (tokens.isLiquidGlass) {
                LiquidGlassBackdrop(isDark = tokens.isDark)
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = if (tokens.isLiquidGlass) Color.Transparent else MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                floatingActionButton = {
                    if (currentTab == KalaTab.TODAY || currentTab == KalaTab.HABITS) {
                        FloatingActionButton(
                            onClick = {
                                editingHabit = null
                                showEditorSheet = true
                            },
                            shape = if (tokens.isLiquidGlass) CircleShape else FloatingActionButtonDefaults.shape,
                            containerColor = if (tokens.isLiquidGlass) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = if (tokens.isLiquidGlass) 6.dp else 2.dp
                            ),
                            modifier = Modifier
                                .then(
                                    if (tokens.isLiquidGlass) {
                                        Modifier.border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.55f),
                                            CircleShape,
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("fab_add_habit"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Buat kebiasaan baru")
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        if (tokens.isLiquidGlass) {
                            LiquidGlassFloatingNavBar(
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it },
                            )
                        } else {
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
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        if (tokens.isLiquidGlass) {
                            LiquidGlassFloatingNavRail(
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it },
                            )
                        } else {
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
                            onSelectHeatmapMode = viewModel::setHeatmapMode,
                            onShiftHeatmapMonth = viewModel::shiftHeatmapMonth,
                            onSelectHeatmapHabitFilter = viewModel::setHeatmapFilterHabitId,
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
                            onSelectWidgetGlassStyle = { style ->
                                viewModel.setWidgetGlassStyle(context, style)
                            },
                            onSelectDefaultFocusHabit = { habitId ->
                                viewModel.setDefaultFocusHabitId(context, habitId)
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

            // Quick-Add Todo Dialog (opened by '+' shortcut on home widgets)
            if (showQuickAddTodoDialog) {
                QuickAddTodoDialog(
                    onDismiss = { showQuickAddTodoDialog = false },
                    onSave = { title, priority ->
                        viewModel.jumpToToday()
                        viewModel.addTodo(title, priority)
                        showQuickAddTodoDialog = false
                    },
                )
            }
        }
    }
}

@Composable
private fun QuickAddTodoDialog(
    onDismiss: () -> Unit,
    onSave: (String, TodoPriority) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TodoPriority.NORMAL) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Tambah Tugas Cepat",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 160) title = it },
                    placeholder = { Text("Tulis agenda hari ini...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (title.isNotBlank()) onSave(title, priority)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("widget_quick_add_input"),
                )
                FilterChip(
                    selected = priority == TodoPriority.HIGH,
                    onClick = {
                        priority = if (priority == TodoPriority.HIGH) TodoPriority.NORMAL else TodoPriority.HIGH
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Flag, contentDescription = null)
                    },
                    label = { Text("Prioritas Penting") },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, priority) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("widget_quick_add_save"),
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
