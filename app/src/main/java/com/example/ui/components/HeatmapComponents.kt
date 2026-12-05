package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Habit
import com.example.domain.HeatmapDay
import com.example.domain.KalaDate
import com.example.domain.MonthlyHeatmapCell
import com.example.domain.MonthlyHeatmapData
import com.example.ui.HeatmapMode
import com.example.ui.theme.HabitAccent
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens

@Composable
fun ConsistencyHeatmapCard(
    mode: HeatmapMode,
    monthlyData: MonthlyHeatmapData,
    annualDays: List<HeatmapDay>,
    activeHabits: List<Habit>,
    selectedHabitId: String?,
    today: KalaDate,
    onSelectMode: (HeatmapMode) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onSelectHabitFilter: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val selectedHabit = remember(activeHabits, selectedHabitId) {
        selectedHabitId?.let { id -> activeHabits.firstOrNull { it.id == id } }
    }
    val habitAccent = remember(selectedHabit, tokens.isDark) {
        selectedHabit?.let { HabitAccent.fromKey(it.colorKey).resolve(tokens.isDark) }
    }

    fun colorForLevel(level: Int): Color {
        if (habitAccent != null) {
            return when (level) {
                1 -> habitAccent.copy(alpha = if (tokens.isDark) 0.34f else 0.25f)
                2 -> habitAccent.copy(alpha = if (tokens.isDark) 0.56f else 0.50f)
                3 -> habitAccent.copy(alpha = if (tokens.isDark) 0.80f else 0.76f)
                4 -> habitAccent
                else -> tokens.heatmapLevel0
            }
        }
        return when (level) {
            1 -> tokens.heatmapLevel1
            2 -> tokens.heatmapLevel2
            3 -> tokens.heatmapLevel3
            4 -> tokens.heatmapLevel4
            else -> tokens.heatmapLevel0
        }
    }

    KalaCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Heatmap Konsistensi",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = when {
                        mode == HeatmapMode.MONTHLY && selectedHabit != null ->
                            "${selectedHabit.title} · ${monthlyData.title}"
                        mode == HeatmapMode.MONTHLY ->
                            "Kalender ${monthlyData.title} · ketuk tanggal"
                        selectedHabit != null ->
                            "52 minggu terakhir · ${selectedHabit.title}"
                        else ->
                            "52 minggu terakhir · semua kebiasaan"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Mode Switcher: Bulanan | Tahunan
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(tokens.recessedSurface)
                    .border(1.dp, tokens.hairlineBorder, RoundedCornerShape(50))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                HeatmapMode.entries.forEach { entry ->
                    val selected = mode == entry
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        label = "heatmapModePill",
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .clickable { onSelectMode(entry) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("heatmap_mode_${entry.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = entry.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (activeHabits.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                item(key = "filter_all") {
                    HeatmapHabitFilterChip(
                        label = "Semua",
                        dotColor = MaterialTheme.colorScheme.primary,
                        selected = selectedHabit == null,
                        onClick = { onSelectHabitFilter(null) },
                        testTag = "heatmap_filter_all",
                    )
                }
                items(activeHabits, key = { "hm_filter_${it.id}" }) { habit ->
                    val dotColor = HabitAccent.fromKey(habit.colorKey).resolve(tokens.isDark)
                    HeatmapHabitFilterChip(
                        label = habit.title,
                        dotColor = dotColor,
                        selected = selectedHabit?.id == habit.id,
                        onClick = { onSelectHabitFilter(habit.id) },
                        testTag = "heatmap_filter_${habit.id}",
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "heatmapModeContent",
        ) { activeMode ->
            when (activeMode) {
                HeatmapMode.MONTHLY -> MonthlyCalendarHeatmapContent(
                    monthlyData = monthlyData,
                    selectedHabit = selectedHabit,
                    today = today,
                    colorForLevel = ::colorForLevel,
                    onShiftMonth = onShiftMonth,
                )

                HeatmapMode.ANNUAL -> AnnualMatrixHeatmapContent(
                    heatmapDays = annualDays,
                    selectedHabit = selectedHabit,
                    today = today,
                    colorForLevel = ::colorForLevel,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Legend Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Rendah",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = tokens.inkMuted,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                (0..4).forEach { lvl ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(colorForLevel(lvl)),
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Tinggi",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = tokens.inkMuted,
            )
        }
    }
}

@Composable
private fun HeatmapHabitFilterChip(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val tokens = KalaThemeTokens.colors
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(if (selected) dotColor.copy(alpha = 0.16f) else tokens.recessedSurface)
            .border(
                width = 1.dp,
                color = if (selected) dotColor else tokens.hairlineBorder,
                shape = RoundedCornerShape(50),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MonthlyCalendarHeatmapContent(
    monthlyData: MonthlyHeatmapData,
    selectedHabit: Habit?,
    today: KalaDate,
    colorForLevel: (Int) -> Color,
    onShiftMonth: (Int) -> Unit,
) {
    val tokens = KalaThemeTokens.colors
    val canGoForward = (monthlyData.year * 12 + monthlyData.month) < (today.year * 12 + today.month)
    var inspectedDateKey by remember(monthlyData.year, monthlyData.month, selectedHabit?.id) {
        val defaultCell = monthlyData.cells.firstOrNull { it.date == today && it.isInMonth }
            ?: monthlyData.cells.lastOrNull { it.isInMonth && !it.isFuture }
        mutableStateOf(defaultCell?.dateKey)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Month Switcher Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(tokens.recessedSurface)
                .border(1.dp, tokens.hairlineBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { onShiftMonth(-1) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("heatmap_prev_month"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Bulan sebelumnya",
                )
            }
            Text(
                text = monthlyData.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            IconButton(
                onClick = { onShiftMonth(1) },
                enabled = canGoForward,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("heatmap_next_month"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Bulan berikutnya",
                )
            }
        }

        // Monthly Summary Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MonthlyMiniMetric(
                label = "Hari Aktif",
                value = "${monthlyData.activeDaysCount}h",
                modifier = Modifier.weight(1f),
            )
            MonthlyMiniMetric(
                label = "Kepatuhan",
                value = "${monthlyData.completionRatePercent}%",
                modifier = Modifier.weight(1f),
            )
            MonthlyMiniMetric(
                label = if (selectedHabit != null) "Tuntas" else "Total Selesai",
                value = "${monthlyData.totalCompletionsCount}",
                modifier = Modifier.weight(1f),
            )
        }

        // Weekday Column Headers
        val dayHeaders = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            dayHeaders.forEach { dayName ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = tokens.inkMuted,
                    )
                }
            }
        }

        // 7-Column Calendar Rows
        val weeks = remember(monthlyData.cells) { monthlyData.cells.chunked(7) }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    week.forEach { cell ->
                        MonthlyCalendarCellView(
                            cell = cell,
                            isToday = cell.date == today,
                            isSelected = inspectedDateKey == cell.dateKey,
                            fillColor = colorForLevel(cell.intensityLevel),
                            onClick = { inspectedDateKey = cell.dateKey },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Selected Day Detail Card
        val inspectedCell = monthlyData.cells.firstOrNull {
            it.dateKey == inspectedDateKey && it.isInMonth && !it.isFuture
        }
        inspectedCell?.let { cell ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.recessedSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = cell.date.formatFullIndonesian(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val detailText = if (selectedHabit != null) {
                        when {
                            cell.completedHabits > 0 -> "Tuntas"
                            cell.progressValue > 0 -> "${cell.progressValue}/${cell.targetValue}"
                            cell.isScheduled -> "Belum tuntas"
                            else -> "Tidak dijadwalkan"
                        }
                    } else {
                        "${cell.completedHabits}/${cell.scheduledHabits} kebiasaan · ${cell.completedTodos} tugas"
                    }
                    Text(
                        text = detailText,
                        style = KalaMonoMetricStyle.copy(fontSize = 11.sp),
                        color = if (cell.intensityLevel >= 4) tokens.sageAccent
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (cell.note.isNotBlank()) {
                    Text(
                        text = "Catatan: ${cell.note}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyCalendarCellView(
    cell: MonthlyHeatmapCell,
    isToday: Boolean,
    isSelected: Boolean,
    fillColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val shape = RoundedCornerShape(10.dp)
    val interactive = cell.isInMonth && !cell.isFuture

    val bg = when {
        !cell.isInMonth -> Color.Transparent
        cell.isFuture -> Color.Transparent
        else -> fillColor
    }
    val textColor = when {
        !cell.isInMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)
        cell.isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
        cell.intensityLevel >= 3 -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderMod = when {
        isSelected && interactive -> Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, shape)
        isToday && cell.isInMonth -> Modifier.border(1.2.dp, MaterialTheme.colorScheme.primary, shape)
        cell.isInMonth && cell.isFuture -> Modifier.border(0.8.dp, tokens.hairlineBorder.copy(alpha = 0.45f), shape)
        else -> Modifier
    }

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(bg)
            .then(borderMod)
            .then(
                if (interactive) {
                    Modifier
                        .clickable(onClick = onClick)
                        .testTag("monthly_cell_${cell.dateKey}")
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = cell.date.dayOfMonth.toString(),
                style = KalaMonoMetricStyle.copy(
                    fontSize = 12.sp,
                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = textColor,
            )
            if (isToday && cell.isInMonth) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (cell.intensityLevel >= 3) Color.White
                            else MaterialTheme.colorScheme.primary
                        ),
                )
            }
        }
    }
}

@Composable
private fun MonthlyMiniMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tokens.recessedSurface)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = KalaMonoMetricStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun AnnualMatrixHeatmapContent(
    heatmapDays: List<HeatmapDay>,
    selectedHabit: Habit?,
    today: KalaDate,
    colorForLevel: (Int) -> Color,
) {
    val tokens = KalaThemeTokens.colors
    val weeks = remember(heatmapDays) { heatmapDays.chunked(7) }
    var inspectedDay by remember(heatmapDays) {
        mutableStateOf(heatmapDays.lastOrNull { it.date == today } ?: heatmapDays.lastOrNull())
    }
    val scrollState = rememberScrollState()

    LaunchedEffect(weeks.size) {
        if (scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(top = 18.dp, end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                val labels = listOf("S", "", "R", "", "J", "", "M")
                labels.forEach { lbl ->
                    Box(modifier = Modifier.height(12.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = tokens.inkMuted,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                weeks.forEachIndexed { weekIndex, week ->
                    val firstDay = week.firstOrNull()?.date
                    val prevFirst = if (weekIndex > 0) weeks[weekIndex - 1].firstOrNull()?.date else null
                    val showMonth = firstDay != null && (weekIndex == 0 || prevFirst?.month != firstDay.month)

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(modifier = Modifier.height(15.dp), contentAlignment = Alignment.CenterStart) {
                            if (showMonth && firstDay != null) {
                                Text(
                                    text = firstDay.monthShortLabel(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                        week.forEach { day ->
                            val isSelected = inspectedDay?.dateKey == day.dateKey
                            val isFuture = day.date > today
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (isFuture) Color.Transparent else colorForLevel(day.intensityLevel))
                                    .then(
                                        if (isSelected && !isFuture) {
                                            Modifier.border(1.5.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(3.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable(enabled = !isFuture) { inspectedDay = day },
                            )
                        }
                    }
                }
            }
        }

        inspectedDay?.let { day ->
            if (day.date <= today) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(tokens.recessedSurface)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = day.date.formatFullIndonesian(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (selectedHabit != null) {
                            when {
                                day.completedHabits > 0 -> "Tuntas"
                                day.scheduledHabits > 0 -> "Belum tuntas"
                                else -> "Tidak dijadwalkan"
                            }
                        } else {
                            "${day.completedHabits}/${day.scheduledHabits} kebiasaan · ${day.completedTodos} tugas"
                        },
                        style = KalaMonoMetricStyle.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
