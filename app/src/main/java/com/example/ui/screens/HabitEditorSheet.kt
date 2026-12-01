package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Habit
import com.example.domain.ScheduleType
import com.example.domain.TimeOfDay
import com.example.ui.components.HabitIcons
import com.example.ui.theme.HabitAccent
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditorSheet(
    initialHabit: Habit?,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit,
) {
    val tokens = KalaThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(initialHabit) { mutableStateOf(initialHabit?.title.orEmpty()) }
    var description by remember(initialHabit) { mutableStateOf(initialHabit?.description.orEmpty()) }
    var category by remember(initialHabit) { mutableStateOf(initialHabit?.category ?: "Rutinitas") }
    var iconKey by remember(initialHabit) { mutableStateOf(initialHabit?.iconKey ?: "check") }
    var colorKey by remember(initialHabit) { mutableStateOf(initialHabit?.colorKey ?: HabitAccent.TERRACOTTA.key) }
    var timeOfDay by remember(initialHabit) { mutableStateOf(initialHabit?.timeOfDay ?: TimeOfDay.MORNING) }
    var scheduleType by remember(initialHabit) { mutableStateOf(initialHabit?.scheduleType ?: ScheduleType.DAILY) }
    var daysMask by remember(initialHabit) { mutableIntStateOf(initialHabit?.scheduledDaysMask ?: 127) }
    var weeklyTarget by remember(initialHabit) { mutableIntStateOf(initialHabit?.weeklyTargetCount ?: 4) }
    var isQuantified by remember(initialHabit) { mutableStateOf((initialHabit?.targetValue ?: 1) > 1) }
    var targetValue by remember(initialHabit) { mutableIntStateOf((initialHabit?.targetValue ?: 1).coerceAtLeast(2)) }
    var unitLabel by remember(initialHabit) { mutableStateOf(initialHabit?.unitLabel ?: "menit") }

    val categories = listOf("Rutinitas", "Kesehatan", "Kebugaran", "Belajar", "Fokus", "Ketenangan")
    val dayLetters = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    val canSave = title.trim().isNotEmpty() &&
        (scheduleType != ScheduleType.SPECIFIC_DAYS || daysMask != 0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = if (initialHabit == null) "Kebiasaan Baru" else "Ubah Kebiasaan",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 100) title = it },
                label = { Text("Nama kebiasaan") },
                placeholder = { Text("Mis. Membaca 20 halaman") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = tokens.hairlineBorder,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_title_input"),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 300) description = it },
                label = { Text("Pemicu atau catatan singkat (opsional)") },
                placeholder = { Text("Mis. Setelah menyeduh kopi pagi") },
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = tokens.hairlineBorder,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            // Category chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Kategori", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                        )
                    }
                }
            }

            // Icon & Accent Color
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ikon & Warna", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HabitIcons.options.forEach { opt ->
                        val selected = iconKey == opt.key
                        val accent = HabitAccent.fromKey(colorKey).resolve(tokens.isDark)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) accent.copy(alpha = 0.18f) else tokens.recessedSurface)
                                .border(
                                    1.5.dp,
                                    if (selected) accent else Color.Transparent,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { iconKey = opt.key },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = opt.icon,
                                contentDescription = opt.label,
                                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HabitAccent.entries.forEach { accentOpt ->
                        val swatchColor = accentOpt.resolve(tokens.isDark)
                        val selected = colorKey == accentOpt.key
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .clickable { colorKey = accentOpt.key },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = accentOpt.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Time of Day
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Waktu Pelaksanaan", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TimeOfDay.entries.forEach { slot ->
                        val selected = timeOfDay == slot
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else tokens.recessedSurface)
                                .border(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else tokens.hairlineBorder,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { timeOfDay = slot }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = slot.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Schedule Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Jadwal & Konsistensi", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ScheduleType.entries.forEach { st ->
                        val selected = scheduleType == st
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else tokens.recessedSurface)
                                .border(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else tokens.hairlineBorder,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { scheduleType = st }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = st.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                if (scheduleType == ScheduleType.SPECIFIC_DAYS) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        dayLetters.forEachIndexed { idx, label ->
                            val bit = 1 shl idx
                            val selected = (daysMask and bit) != 0
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else tokens.recessedSurface)
                                    .clickable { daysMask = daysMask xor bit }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else if (scheduleType == ScheduleType.WEEKLY_TARGET) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(tokens.recessedSurface)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Target mingguan", style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (weeklyTarget > 1) weeklyTarget-- },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Kurangi target mingguan")
                            }
                            Text(
                                text = "${weeklyTarget}x / minggu",
                                style = KalaMonoMetricStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                            )
                            IconButton(
                                onClick = { if (weeklyTarget < 7) weeklyTarget++ },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Tambah target mingguan")
                            }
                        }
                    }
                }
            }

            // Target Value (Binary vs Quantified)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Target Terukur Harian", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (isQuantified) "Hitung jumlah per hari (mis. 8 gelas)" else "Cukup sekali centang per hari",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = isQuantified,
                        onCheckedChange = { isQuantified = it },
                    )
                }

                if (isQuantified) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(tokens.recessedSurface)
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { if (targetValue > 2) targetValue-- },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Kurangi target")
                            }
                            Text(
                                text = targetValue.toString(),
                                style = KalaMonoMetricStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                            IconButton(
                                onClick = { if (targetValue < 10000) targetValue++ },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Tambah target")
                            }
                        }

                        OutlinedTextField(
                            value = unitLabel,
                            onValueChange = { if (it.length <= 30) unitLabel = it },
                            label = { Text("Satuan") },
                            placeholder = { Text("gelas / menit") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Batal")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val now = System.currentTimeMillis()
                        val resolvedTarget = if (isQuantified) targetValue.coerceIn(2, 10000) else 1
                        val resolvedUnit = if (isQuantified) unitLabel.trim() else ""
                        val saved = Habit(
                            id = initialHabit?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            description = description.trim(),
                            category = category.trim().ifBlank { "Rutinitas" },
                            iconKey = iconKey,
                            colorKey = colorKey,
                            timeOfDay = timeOfDay,
                            scheduleType = scheduleType,
                            scheduledDaysMask = if (scheduleType == ScheduleType.SPECIFIC_DAYS) daysMask else 127,
                            weeklyTargetCount = weeklyTarget.coerceIn(1, 7),
                            targetValue = resolvedTarget,
                            unitLabel = resolvedUnit,
                            isArchived = initialHabit?.isArchived ?: false,
                            sortOrder = initialHabit?.sortOrder ?: 0,
                            createdAtMillis = initialHabit?.createdAtMillis ?: now,
                            updatedAtMillis = now,
                        )
                        onSave(saved)
                    },
                    enabled = canSave,
                    modifier = Modifier.testTag("save_habit_button"),
                ) {
                    Text("Simpan Kebiasaan")
                }
            }
        }
    }
}
