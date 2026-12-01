package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Habit
import com.example.domain.HabitTemplate
import com.example.domain.HabitTemplates
import com.example.domain.ScheduleType
import com.example.ui.KalaUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.HabitIcons
import com.example.ui.components.KalaCard
import com.example.ui.components.StreakBadge
import com.example.ui.theme.HabitAccent
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens

@Composable
fun HabitsManagerScreen(
    uiState: KalaUiState,
    onOpenCreateHabit: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    onOpenHabitDetail: (Habit) -> Unit,
    onSetArchived: (String, Boolean) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onAddTemplate: (HabitTemplate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    var searchQuery by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }

    val baseList = if (showArchived) uiState.archivedHabits else uiState.activeHabits
    val displayedHabits = remember(baseList, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) baseList
        else baseList.filter {
            it.title.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }

    val existingTitles = remember(uiState.activeHabits, uiState.archivedHabits) {
        (uiState.activeHabits + uiState.archivedHabits).map { it.title.lowercase() }.toSet()
    }
    val availableTemplates = remember(existingTitles) {
        HabitTemplates.curated.filter { it.title.lowercase() !in existingTitles }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "manager_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "PUSTAKA KEBIASAAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Kelola Rutinitas",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Button(
                        onClick = onOpenCreateHabit,
                        modifier = Modifier.testTag("manager_create_habit_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Baru")
                    }
                }
            }

            item(key = "search_and_tabs") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari kebiasaan atau kategori...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = tokens.hairlineBorder,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                        ),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("habits_search_input"),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showArchived,
                            onClick = { showArchived = false },
                            label = { Text("Aktif (${uiState.activeHabits.size})") },
                            modifier = Modifier.testTag("filter_active_habits"),
                        )
                        FilterChip(
                            selected = showArchived,
                            onClick = { showArchived = true },
                            label = { Text("Diarsipkan (${uiState.archivedHabits.size})") },
                            modifier = Modifier.testTag("filter_archived_habits"),
                        )
                    }
                }
            }

            if (displayedHabits.isEmpty()) {
                item(key = "empty_manager") {
                    KalaCard(containerColor = tokens.recessedSurface.copy(alpha = 0.5f)) {
                        Text(
                            text = if (showArchived) "Belum ada kebiasaan yang diarsipkan."
                            else if (searchQuery.isNotBlank()) "Tidak ditemukan kebiasaan yang cocok dengan \"$searchQuery\"."
                            else "Belum ada kebiasaan aktif. Buat kebiasaan baru atau pilih template di bawah.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(displayedHabits, key = { it.id }) { habit ->
                    val streak = uiState.habitStreaks[habit.id]
                    val accent = HabitAccent.fromKey(habit.colorKey).resolve(tokens.isDark)
                    val last7Days = remember(uiState.today) {
                        (6 downTo 0).map { offset -> uiState.today.minusDays(offset.toLong()) }
                    }

                    KalaCard(
                        onClick = { onOpenHabitDetail(habit) },
                        contentPadding = 14.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = HabitIcons.resolve(habit.iconKey),
                                    contentDescription = null,
                                    tint = accent,
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${habit.scheduleSummary()} · ${habit.timeOfDay.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            StreakBadge(
                                streakCount = streak?.currentStreak ?: 0,
                                unitSuffix = if (habit.scheduleType == ScheduleType.WEEKLY_TARGET) "m" else "h",
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 7-day mini status dots + best streak + quick actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                last7Days.forEach { d ->
                                    val done = uiState.logsByHabitAndDate["${habit.id}_${d.toIsoString()}"]?.isCompleted == true
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (done) accent else tokens.recessedSurface),
                                        )
                                        Text(
                                            text = d.dayOneLetter(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = tokens.inkMuted,
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Rekor ${streak?.bestStreak ?: 0}",
                                    style = KalaMonoMetricStyle.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                                IconButton(
                                    onClick = { onEditHabit(habit) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Ubah ${habit.title}", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onSetArchived(habit.id, !habit.isArchived) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Icon(
                                        imageVector = if (habit.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                        contentDescription = if (habit.isArchived) "Aktifkan kembali" else "Arsipkan",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteHabit(habit.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus ${habit.title}",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (availableTemplates.isNotEmpty() && !showArchived) {
                item(key = "templates_header") {
                    Spacer(modifier = Modifier.height(6.dp))
                    EditorialSectionHeader(title = "Inspirasi Kebiasaan")
                }

                items(availableTemplates, key = { "tpl_${it.title}" }) { tpl ->
                    val accent = HabitAccent.fromKey(tpl.colorKey).resolve(tokens.isDark)
                    KalaCard(contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = HabitIcons.resolve(tpl.iconKey),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tpl.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = tpl.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            OutlinedButton(onClick = { onAddTemplate(tpl) }) {
                                Text("Tambah")
                            }
                        }
                    }
                }
            }
        }
    }
}
