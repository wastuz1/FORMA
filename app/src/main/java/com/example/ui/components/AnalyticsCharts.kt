package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ConsistencyBreakdown
import com.example.domain.DayCompletionBar
import com.example.domain.KalaDate
import com.example.domain.WeeklyReviewSummary
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens

@Composable
fun ConsistencyScoreCard(
    breakdown: ConsistencyBreakdown,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val animatedScore by animateFloatAsState(
        targetValue = breakdown.overallScore / 100f,
        animationSpec = tween(durationMillis = 650),
        label = "consistencyArc",
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = tokens.recessedSurfaceStrong

    KalaCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                modifier = Modifier.size(106.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 10.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    if (animatedScore > 0f) {
                        drawArc(
                            color = primaryColor,
                            startAngle = 135f,
                            sweepAngle = 270f * animatedScore,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${breakdown.overallScore}",
                        style = KalaMonoMetricStyle.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "SKOR",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Skor Konsistensi",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                ScoreBreakdownRow("Kepatuhan 30h", "${breakdown.completionRatePercent}%", breakdown.completionRatePercent / 100f, primaryColor)
                ScoreBreakdownRow("Stabilitas Streak", "${breakdown.streakStabilityPercent}%", breakdown.streakStabilityPercent / 100f, tokens.ochreAccent)
                ScoreBreakdownRow("Target Minggu Ini", "${breakdown.weeklyTargetAdherencePercent}%", breakdown.weeklyTargetAdherencePercent / 100f, tokens.sageAccent)
            }
        }
    }
}

@Composable
private fun ScoreBreakdownRow(
    label: String,
    valueText: String,
    fraction: Float,
    color: Color,
) {
    val tokens = KalaThemeTokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = valueText,
                style = KalaMonoMetricStyle.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(tokens.recessedSurface),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color),
            )
        }
    }
}

@Composable
fun WeeklyBarChartCard(
    summary: WeeklyReviewSummary,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    var selectedBar by remember(summary.weekKey) { mutableStateOf<DayCompletionBar?>(null) }
    val primary = MaterialTheme.colorScheme.primary
    val track = tokens.recessedSurface

    KalaCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Ritme Harian Minggu Ini",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${summary.totalHabitsCompleted} kebiasaan · ${summary.totalTodosCompleted} tugas tuntas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            val delta = summary.previousWeekDeltaPercent
            val isPositive = delta >= 0
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isPositive) tokens.sageContainer else MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = if (isPositive) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                    contentDescription = null,
                    tint = if (isPositive) tokens.sageOnContainer else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "${if (isPositive) "+" else ""}$delta%",
                    style = KalaMonoMetricStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = if (isPositive) tokens.sageOnContainer else MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            summary.dailyBars.forEach { bar ->
                val isSelected = selectedBar?.date == bar.date
                val barFraction by animateFloatAsState(
                    targetValue = bar.completionRatio.coerceIn(0f, 1f),
                    animationSpec = tween(450),
                    label = "weekBar",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedBar = if (isSelected) null else bar }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = if (bar.scheduledHabits > 0) "${(bar.completionRatio * 100).toInt()}%" else "–",
                        style = KalaMonoMetricStyle.copy(fontSize = 10.sp),
                        color = if (isSelected) primary else tokens.inkMuted,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(82.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(track),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (barFraction > 0f) {
                                val h = size.height * barFraction
                                drawRoundRect(
                                    color = if (bar.completionRatio >= 1f) tokens.sageAccent else primary,
                                    topLeft = Offset(0f, size.height - h),
                                    size = Size(size.width, h),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bar.date.dayInitialShort(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        selectedBar?.let { bar ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${bar.date.formatIndonesianHeader()}: ${bar.completedHabits}/${bar.scheduledHabits} kebiasaan selesai, ${bar.completedTodos} tugas tuntas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun MiniHabitHeatmap(
    dates: List<Pair<KalaDate, Boolean>>,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val weeks = remember(dates) { dates.chunked(7) }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        weeks.forEach { week ->
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                week.forEach { (_, done) ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (done) accentColor else tokens.recessedSurface),
                    )
                }
            }
        }
    }
}
