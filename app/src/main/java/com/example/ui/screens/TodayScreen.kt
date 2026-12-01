package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DailyTodo
import com.example.domain.Habit
import com.example.domain.HabitTemplates
import com.example.domain.TimeOfDay
import com.example.domain.TodoPriority
import com.example.notifications.FormaNotificationHelper
import com.example.ui.HabitFilter
import com.example.ui.HabitWithLog
import com.example.ui.KalaUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.HabitCheckRing
import com.example.ui.components.HabitIcons
import com.example.ui.components.KalaCard
import com.example.ui.components.StreakBadge
import com.example.ui.components.SyncStatusPill
import com.example.ui.components.WeekStripCalendar
import com.example.ui.components.liquidGlassChrome
import com.example.ui.theme.HabitAccent
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens

@Composable
fun TodayScreen(
    uiState: KalaUiState,
    onSelectDate: (com.example.domain.KalaDate) -> Unit,
    onJumpToToday: () -> Unit,
    onSetFilter: (HabitFilter) -> Unit,
    onToggleHabit: (Habit) -> Unit,
    onStepHabitProgress: (Habit, Int) -> Unit,
    onOpenHabitDetail: (Habit) -> Unit,
    onOpenCreateHabit: () -> Unit,
    onApplyStarterTemplates: () -> Unit,
    onAddTodo: (String, TodoPriority) -> Unit,
    onToggleTodo: (String) -> Unit,
    onMoveTodoNextDay: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onCarryOverYesterdayTodos: () -> Unit,
    onDismissCarryOver: () -> Unit,
    onOpenSyncTab: () -> Unit,
    onDismissNotificationBanner: () -> Unit,
    onNotificationPermissionGranted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    var newTodoTitle by remember { mutableStateOf("") }
    var newTodoPriority by remember { mutableStateOf(TodoPriority.NORMAL) }
    var hasNotifPermission by remember {
        mutableStateOf(FormaNotificationHelper.hasNotificationPermission(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = FormaNotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted && FormaNotificationHelper.hasNotificationPermission(context)
        if (hasNotifPermission) {
            onNotificationPermissionGranted()
        }
    }

    val filteredHabits = remember(uiState.scheduledHabitsForSelectedDate, uiState.todayFilter) {
        when (uiState.todayFilter) {
            HabitFilter.ALL -> uiState.scheduledHabitsForSelectedDate
            HabitFilter.REMAINING -> uiState.scheduledHabitsForSelectedDate.filter { !it.isCompleted }
            HabitFilter.COMPLETED -> uiState.scheduledHabitsForSelectedDate.filter { it.isCompleted }
        }
    }
    val groupedHabits = remember(filteredHabits) {
        TimeOfDay.entries.mapNotNull { slot ->
            val items = filteredHabits.filter { it.habit.timeOfDay == slot }
            if (items.isEmpty()) null else slot to items
        }
    }

    val habitsCompleted = uiState.scheduledHabitsForSelectedDate.count { it.isCompleted }
    val habitsTotal = uiState.scheduledHabitsForSelectedDate.size
    val todosCompleted = uiState.todosForSelectedDate.count { it.isCompleted }
    val todosTotal = uiState.todosForSelectedDate.size
    val allHabitsDone = habitsTotal > 0 && habitsCompleted == habitsTotal

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Editorial Masthead
            item(key = "masthead") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (uiState.selectedDate == uiState.today) "FORMA · JURNAL HARI INI"
                            else "FORMA · ${uiState.selectedDate.year}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (uiState.selectedDate != uiState.today) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onJumpToToday)
                                        .testTag("jump_today_chip"),
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = "Ke Hari Ini",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                            SyncStatusPill(syncState = uiState.syncState, onClick = onOpenSyncTab)
                        }
                    }

                    Text(
                        text = uiState.selectedDate.formatIndonesianHeader(),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // 7-day Calendar Strip
            item(key = "week_strip") {
                WeekStripCalendar(
                    weekDays = uiState.weekDays,
                    selectedDate = uiState.selectedDate,
                    today = uiState.today,
                    onSelectDate = onSelectDate,
                )
            }

            // Daily Momentum Summary Card
            item(key = "momentum_card") {
                val totalScheduledAndTodos = habitsTotal + todosTotal
                val totalCompleted = habitsCompleted + todosCompleted
                val progressRatio = if (totalScheduledAndTodos == 0) 0f
                else (totalCompleted.toFloat() / totalScheduledAndTodos).coerceIn(0f, 1f)

                KalaCard(
                    containerColor = if (allHabitsDone) tokens.sageContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surface,
                    borderColor = if (allHabitsDone) tokens.sageAccent.copy(alpha = 0.45f)
                    else tokens.hairlineBorder,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (allHabitsDone) "Ritme Hari Ini Tuntas" else "Momentum Harian",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$habitsCompleted/$habitsTotal kebiasaan · $todosCompleted/$todosTotal tugas",
                                style = KalaMonoMetricStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (uiState.consistencyBreakdown.perfectDayStreak > 0) {
                            StreakBadge(
                                streakCount = uiState.consistencyBreakdown.perfectDayStreak,
                                unitSuffix = "h sempurna",
                            )
                        } else {
                            Text(
                                text = "${(progressRatio * 100).toInt()}%",
                                style = KalaMonoMetricStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (allHabitsDone) tokens.sageAccent else MaterialTheme.colorScheme.primary,
                        trackColor = tokens.recessedSurface,
                        strokeCap = StrokeCap.Round,
                    )
                }
            }

            // Yesterday Carry-over Banner
            if (uiState.unfinishedYesterdayTodos.isNotEmpty()) {
                item(key = "carry_over_banner") {
                    KalaCard(
                        containerColor = tokens.ochreContainer.copy(alpha = 0.7f),
                        borderColor = tokens.ochreAccent.copy(alpha = 0.45f),
                        contentPadding = 14.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${uiState.unfinishedYesterdayTodos.size} tugas kemarin belum selesai",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.ochreOnContainer,
                                )
                                Text(
                                    text = "Pindahkan ke daftar hari ini agar tetap terpantau.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.ochreOnContainer.copy(alpha = 0.85f),
                                )
                            }
                            IconButton(
                                onClick = onDismissCarryOver,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup pengingat tugas kemarin",
                                    tint = tokens.ochreOnContainer,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = onCarryOverYesterdayTodos,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = tokens.ochreAccent,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.testTag("carry_over_button"),
                            ) {
                                Text("Pindahkan Semua")
                            }
                            TextButton(onClick = onDismissCarryOver) {
                                Text("Abaikan", color = tokens.ochreOnContainer)
                            }
                        }
                    }
                }
            }

            // Notification Permission Prompt Banner (Android 13+)
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                uiState.selectedDate == uiState.today &&
                !hasNotifPermission &&
                !uiState.reminderSettings.permissionBannerDismissed &&
                uiState.reminderSettings.masterEnabled
            ) {
                item(key = "notification_permission_banner") {
                    KalaCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        contentPadding = 14.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "Aktifkan Pengingat FORMA",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Terima ringkasan jam rutin & rekap malam dengan tombol Tandai Selesai jika ada agenda terlewat.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier.testTag("allow_notifications_banner_button"),
                            ) {
                                Text("Izinkan")
                            }
                            TextButton(
                                onClick = onDismissNotificationBanner,
                                modifier = Modifier.testTag("dismiss_notifications_banner_button"),
                            ) {
                                Text("Nanti")
                            }
                        }
                    }
                }
            }

            // Habits Header + Filter Pills
            item(key = "habits_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialSectionHeader(
                        title = "Kebiasaan",
                        trailingCount = if (habitsTotal > 0) "$habitsCompleted/$habitsTotal" else null,
                    )
                    if (uiState.activeHabits.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HabitFilter.entries.forEach { filter ->
                                FilterChip(
                                    selected = uiState.todayFilter == filter,
                                    onClick = { onSetFilter(filter) },
                                    label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                    modifier = Modifier.testTag("habit_filter_${filter.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }

            // Habits Empty State or Grouped List
            if (uiState.activeHabits.isEmpty()) {
                item(key = "habits_empty") {
                    KalaCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Spa,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = "Mulai Ritme Pertama Anda",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Bangun kebiasaan harian yang realistis, lacak target terukur, dan jaga streak Anda tetap hidup.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = onOpenCreateHabit,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("empty_create_habit_button"),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Buat Kebiasaan")
                                }
                                OutlinedButton(
                                    onClick = onApplyStarterTemplates,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("empty_starter_pack_button"),
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Paket Awal (${HabitTemplates.curated.size})")
                                }
                            }
                        }
                    }
                }
            } else if (filteredHabits.isEmpty()) {
                item(key = "habits_filtered_empty") {
                    KalaCard(containerColor = tokens.recessedSurface.copy(alpha = 0.5f)) {
                        Text(
                            text = when (uiState.todayFilter) {
                                HabitFilter.REMAINING -> "Semua kebiasaan terjadwal untuk tanggal ini sudah selesai."
                                HabitFilter.COMPLETED -> "Belum ada kebiasaan yang ditandai selesai pada tanggal ini."
                                HabitFilter.ALL -> "Tidak ada kebiasaan yang dijadwalkan untuk hari ini."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                groupedHabits.forEach { (slot, itemsInSlot) ->
                    item(key = "slot_header_${slot.name}") {
                        Text(
                            text = slot.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    items(itemsInSlot, key = { it.habit.id }) { item ->
                        HabitRowCard(
                            item = item,
                            onToggle = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleHabit(item.habit)
                            },
                            onStep = { delta ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStepHabitProgress(item.habit, delta)
                            },
                            onOpenDetail = { onOpenHabitDetail(item.habit) },
                        )
                    }
                }
            }

            // Daily To-Do Section
            item(key = "todos_header") {
                Spacer(modifier = Modifier.height(4.dp))
                EditorialSectionHeader(
                    title = "Tugas Harian",
                    trailingCount = if (todosTotal > 0) "$todosCompleted/$todosTotal" else null,
                )
            }

            item(key = "todo_quick_add") {
                KalaCard(contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newTodoTitle,
                            onValueChange = { if (it.length <= 160) newTodoTitle = it },
                            placeholder = {
                                Text(
                                    "Tambah tugas untuk ${uiState.selectedDate.formatShortDayMonth()}...",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newTodoTitle.isNotBlank()) {
                                        onAddTodo(newTodoTitle, newTodoPriority)
                                        newTodoTitle = ""
                                        newTodoPriority = TodoPriority.NORMAL
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = tokens.hairlineBorder,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                            ),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("todo_quick_input"),
                        )

                        IconButton(
                            onClick = {
                                newTodoPriority = if (newTodoPriority == TodoPriority.HIGH) {
                                    TodoPriority.NORMAL
                                } else {
                                    TodoPriority.HIGH
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (newTodoPriority == TodoPriority.HIGH) MaterialTheme.colorScheme.primaryContainer
                                    else tokens.recessedSurface
                                )
                                .testTag("todo_priority_toggle"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = "Tandai prioritas penting",
                                tint = if (newTodoPriority == TodoPriority.HIGH) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        IconButton(
                            onClick = {
                                if (newTodoTitle.isNotBlank()) {
                                    onAddTodo(newTodoTitle, newTodoPriority)
                                    newTodoTitle = ""
                                    newTodoPriority = TodoPriority.NORMAL
                                }
                            },
                            enabled = newTodoTitle.isNotBlank(),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (newTodoTitle.isNotBlank()) MaterialTheme.colorScheme.primary
                                    else tokens.recessedSurface
                                )
                                .testTag("todo_add_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Tambah tugas",
                                tint = if (newTodoTitle.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                                else tokens.inkMuted,
                            )
                        }
                    }
                }
            }

            if (uiState.todosForSelectedDate.isEmpty()) {
                item(key = "todos_empty") {
                    Text(
                        text = "Belum ada tugas harian pada tanggal ini. Tulis agenda singkat di atas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            } else {
                items(uiState.todosForSelectedDate, key = { "todo_${it.id}" }) { todo ->
                    TodoRowCard(
                        todo = todo,
                        onToggle = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleTodo(todo.id)
                        },
                        onMoveNextDay = { onMoveTodoNextDay(todo.id) },
                        onDelete = { onDeleteTodo(todo.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitRowCard(
    item: HabitWithLog,
    onToggle: () -> Unit,
    onStep: (Int) -> Unit,
    onOpenDetail: () -> Unit,
) {
    val tokens = KalaThemeTokens.colors
    val habit = item.habit
    val accent = HabitAccent.fromKey(habit.colorKey).resolve(tokens.isDark)
    val target = habit.targetValue.coerceAtLeast(1)
    val progressFraction = (item.progressValue.toFloat() / target.toFloat()).coerceIn(0f, 1f)

    KalaCard(
        containerColor = if (item.isCompleted) MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
        else MaterialTheme.colorScheme.surface,
        borderColor = if (item.isCompleted) accent.copy(alpha = 0.35f) else tokens.hairlineBorder,
        contentPadding = 12.dp,
        onClick = onOpenDetail,
        modifier = Modifier.testTag("habit_card_${habit.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HabitCheckRing(
                progress = progressFraction,
                isCompleted = item.isCompleted,
                accentColor = accent,
                contentDesc = if (item.isCompleted) "Batalkan ${habit.title}" else "Tandai ${habit.title} selesai",
                onClick = onToggle,
                modifier = Modifier.testTag("habit_check_${habit.id}"),
            )

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HabitIcons.resolve(habit.iconKey),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (item.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = buildString {
                    if (habit.isQuantified) {
                        append("${item.progressValue}/$target")
                        if (habit.unitLabel.isNotBlank()) append(" ${habit.unitLabel}")
                    } else if (habit.description.isNotBlank()) {
                        append(habit.description)
                    } else {
                        append(habit.category)
                    }
                }
                Text(
                    text = subtitle,
                    style = if (habit.isQuantified) KalaMonoMetricStyle.copy(fontSize = 12.sp)
                    else MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (habit.isQuantified) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = { onStep(-1) },
                        enabled = item.progressValue > 0,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp),
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Kurangi progres", modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = { onStep(1) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.14f)),
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Tambah progres",
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            StreakBadge(
                streakCount = item.streak.currentStreak,
                unitSuffix = if (habit.scheduleType == com.example.domain.ScheduleType.WEEKLY_TARGET) "m" else "h",
            )
        }

        AnimatedVisibility(
            visible = habit.isQuantified && item.progressValue > 0 && !item.isCompleted,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = tokens.recessedSurface,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun TodoRowCard(
    todo: DailyTodo,
    onToggle: () -> Unit,
    onMoveNextDay: () -> Unit,
    onDelete: () -> Unit,
) {
    val tokens = KalaThemeTokens.colors
    val isHigh = todo.priority == TodoPriority.HIGH
    val todoShape = MaterialTheme.shapes.small
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("todo_card_${todo.id}"),
        shape = todoShape,
        color = if (tokens.isLiquidGlass) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.surface,
        border = if (tokens.isLiquidGlass) {
            null
        } else {
            BorderStroke(
                width = 1.dp,
                color = if (isHigh && !todo.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else tokens.hairlineBorder,
            )
        },
        shadowElevation = if (tokens.isLiquidGlass) 2.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (tokens.isLiquidGlass) {
                        Modifier.liquidGlassChrome(
                            shape = todoShape,
                            baseColor = MaterialTheme.colorScheme.surface,
                            borderWidthDp = 1.0f,
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onToggle)
                    .testTag("todo_check_${todo.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (todo.isCompleted) tokens.sageAccent else tokens.recessedSurface)
                        .border(
                            width = 1.5.dp,
                            color = if (todo.isCompleted) tokens.sageAccent else tokens.inkMuted,
                            shape = RoundedCornerShape(6.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (todo.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selesai",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (todo.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                )
                if (isHigh && !todo.isCompleted) {
                    Text(
                        text = "Prioritas Penting",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (!todo.isCompleted) {
                IconButton(
                    onClick = onMoveNextDay,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ScheduleSend,
                        contentDescription = "Pindah ke besok",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("todo_delete_${todo.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus tugas",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
