package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.KalaDate
import com.example.ui.HeatmapMode
import com.example.ui.KalaUiState
import com.example.ui.components.ConsistencyHeatmapCard
import com.example.ui.components.ConsistencyScoreCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.KalaCard
import com.example.ui.components.WeeklyBarChartCard
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens

@Composable
fun InsightsScreen(
    uiState: KalaUiState,
    onSelectHeatmapMode: (HeatmapMode) -> Unit,
    onShiftHeatmapMonth: (Int) -> Unit,
    onSelectHeatmapHabitFilter: (String?) -> Unit,
    onShiftReviewWeek: (Int) -> Unit,
    onSaveWeeklyReview: (weekKey: String, note: String, moodRating: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val summary = uiState.weeklyReviewSummary
    val currentWeekStart = uiState.today.startOfWeek()
    val canGoForward = summary.weekStart < currentWeekStart

    var reflectionDraft by remember(summary.weekKey, uiState.activeWeeklyReview) {
        mutableStateOf(uiState.activeWeeklyReview?.reflectionNote.orEmpty())
    }
    var moodDraft by remember(summary.weekKey, uiState.activeWeeklyReview) {
        mutableIntStateOf(uiState.activeWeeklyReview?.moodRating ?: 0)
    }

    LaunchedEffect(uiState.activeWeeklyReview) {
        if (uiState.activeWeeklyReview != null) {
            reflectionDraft = uiState.activeWeeklyReview.reflectionNote
            moodDraft = uiState.activeWeeklyReview.moodRating
        }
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "insights_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ANALITIK & RITME",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Wawasan Konsistensi",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // Highlight Metric Pair
            item(key = "highlight_pair") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KalaCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = tokens.ochreAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Hari Sempurna",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${uiState.consistencyBreakdown.perfectDayStreak} hari",
                            style = KalaMonoMetricStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Rekor terbaik: ${uiState.consistencyBreakdown.longestPerfectDayStreak}h",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    KalaCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = tokens.sageAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Total Tuntas",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${uiState.consistencyBreakdown.totalCompletionsAllTime}",
                            style = KalaMonoMetricStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${uiState.activeHabits.size} kebiasaan aktif",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Consistency Score Gauge
            item(key = "consistency_score") {
                ConsistencyScoreCard(breakdown = uiState.consistencyBreakdown)
            }

            // Monthly / Annual Consistency Heatmap with Habit Filter
            item(key = "consistency_heatmap") {
                ConsistencyHeatmapCard(
                    mode = uiState.heatmapMode,
                    monthlyData = uiState.monthlyHeatmap,
                    annualDays = uiState.heatmapDays,
                    activeHabits = uiState.activeHabits,
                    selectedHabitId = uiState.heatmapFilterHabitId,
                    today = uiState.today,
                    onSelectMode = onSelectHeatmapMode,
                    onShiftMonth = onShiftHeatmapMonth,
                    onSelectHabitFilter = onSelectHeatmapHabitFilter,
                )
            }

            // Weekly Review Header & Week Switcher
            item(key = "weekly_review_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialSectionHeader(
                        title = "Tinjauan Mingguan",
                        trailingCount = "${summary.weeklyCompletionPercent}%",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, tokens.hairlineBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { onShiftReviewWeek(-1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("prev_week_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Minggu sebelumnya",
                            )
                        }
                        Text(
                            text = KalaDate.formatWeekRange(summary.weekStart),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        IconButton(
                            onClick = { onShiftReviewWeek(1) },
                            enabled = canGoForward,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("next_week_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Minggu berikutnya",
                            )
                        }
                    }
                }
            }

            // Weekly Bar Chart
            item(key = "weekly_bar_chart") {
                WeeklyBarChartCard(summary = summary)
            }

            // Strongest & Needs Attention Habits
            if (summary.strongestHabit != null || summary.needsAttentionHabit != null) {
                item(key = "weekly_callouts") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        summary.strongestHabit?.let { (habit, pct) ->
                            KalaCard(
                                modifier = Modifier.weight(1f),
                                containerColor = tokens.sageContainer.copy(alpha = 0.55f),
                                borderColor = tokens.sageAccent.copy(alpha = 0.4f),
                                contentPadding = 14.dp,
                            ) {
                                Text(
                                    text = "PALING KONSISTEN",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = tokens.sageOnContainer,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$pct% tercapai",
                                    style = KalaMonoMetricStyle.copy(fontSize = 12.sp),
                                    color = tokens.sageOnContainer,
                                )
                            }
                        }

                        summary.needsAttentionHabit?.let { (habit, pct) ->
                            KalaCard(
                                modifier = Modifier.weight(1f),
                                containerColor = tokens.ochreContainer.copy(alpha = 0.55f),
                                borderColor = tokens.ochreAccent.copy(alpha = 0.4f),
                                contentPadding = 14.dp,
                            ) {
                                Text(
                                    text = "PERLU PERHATIAN",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = tokens.ochreOnContainer,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$pct% tercapai",
                                    style = KalaMonoMetricStyle.copy(fontSize = 12.sp),
                                    color = tokens.ochreOnContainer,
                                )
                            }
                        }
                    }
                }
            }

            // Weekly Reflection Journal Card
            item(key = "weekly_reflection") {
                KalaCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Catatan Refleksi Mingguan",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bagaimana energi & ritme Anda pada minggu ini?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val moodLabels = listOf(1 to "Berat", 2 to "Pelan", 3 to "Stabil", 4 to "Lancar", 5 to "Prima")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        moodLabels.forEach { (rating, label) ->
                            val selected = moodDraft == rating
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else tokens.recessedSurface
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else tokens.hairlineBorder,
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable { moodDraft = rating }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = reflectionDraft,
                        onValueChange = { if (it.length <= 1000) reflectionDraft = it },
                        placeholder = { Text("Tulis kemenangan kecil, hambatan, atau penyesuaian jadwal...") },
                        minLines = 3,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = tokens.hairlineBorder,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weekly_reflection_input"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onSaveWeeklyReview(summary.weekKey, reflectionDraft, moodDraft) },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("save_weekly_reflection_button"),
                    ) {
                        Text("Simpan Refleksi")
                    }
                }
            }
        }
    }
}
