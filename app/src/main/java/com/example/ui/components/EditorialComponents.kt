package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.SyncState
import com.example.domain.KalaDate
import com.example.ui.DayStripItem
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens

data class HabitIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

object HabitIcons {
    val options = listOf(
        HabitIconOption("check", "Umum", Icons.Rounded.Check),
        HabitIconOption("water", "Hidrasi", Icons.Rounded.WaterDrop),
        HabitIconOption("book", "Baca", Icons.AutoMirrored.Rounded.MenuBook),
        HabitIconOption("run", "Lari", Icons.AutoMirrored.Rounded.DirectionsRun),
        HabitIconOption("gym", "Latihan", Icons.Rounded.FitnessCenter),
        HabitIconOption("journal", "Jurnal", Icons.Rounded.EditNote),
        HabitIconOption("focus", "Fokus", Icons.Rounded.Timer),
        HabitIconOption("mindful", "Tenang", Icons.Rounded.SelfImprovement),
        HabitIconOption("sleep", "Tidur", Icons.Rounded.Bedtime),
        HabitIconOption("sun", "Pagi", Icons.Rounded.WbSunny),
        HabitIconOption("spark", "Kreatif", Icons.Rounded.AutoAwesome),
    )

    fun resolve(key: String): ImageVector =
        options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.Check
}

@Composable
fun KalaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = KalaThemeTokens.colors.hairlineBorder,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = KalaThemeTokens.colors
    val shape = MaterialTheme.shapes.medium
    if (tokens.isLiquidGlass) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
            shape = shape,
            color = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = if (tokens.isDark) 6.dp else 3.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassChrome(shape = shape, baseColor = containerColor)
                    .padding(contentPadding),
                content = content,
            )
        }
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun EditorialSectionHeader(
    title: String,
    trailingCount: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (trailingCount != null) {
                Text(
                    text = trailingCount,
                    style = KalaMonoMetricStyle.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = 1.dp, color = KalaThemeTokens.colors.hairlineBorder)
    }
}

@Composable
fun HabitCheckRing(
    progress: Float,
    isCompleted: Boolean,
    accentColor: Color,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ringProgress",
    )
    val scale by animateFloatAsState(
        targetValue = if (isCompleted) 1.0f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ringScale",
    )
    val fillBg by animateColorAsState(
        targetValue = if (isCompleted) accentColor else Color.Transparent,
        label = "ringBg",
    )
    val trackColor = KalaThemeTokens.colors.recessedSurfaceStrong

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .scale(scale),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.6.dp.toPx()
                drawCircle(
                    color = trackColor,
                    style = Stroke(width = strokeWidth),
                )
                if (animatedProgress > 0f && !isCompleted) {
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
                if (isCompleted) {
                    drawCircle(color = fillBg)
                }
            }
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun StreakBadge(
    streakCount: Int,
    unitSuffix: String = "h",
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val active = streakCount > 0
    val bg = if (active) tokens.ochreContainer else tokens.recessedSurface
    val fg = if (active) tokens.ochreOnContainer else tokens.inkMuted

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalFireDepartment,
            contentDescription = null,
            tint = if (active) tokens.ochreAccent else tokens.inkMuted,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = "$streakCount$unitSuffix",
            style = KalaMonoMetricStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = fg,
        )
    }
}

@Composable
fun WeekStripCalendar(
    weekDays: List<DayStripItem>,
    selectedDate: KalaDate,
    today: KalaDate,
    onSelectDate: (KalaDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        weekDays.forEach { item ->
            val isSelected = item.date == selectedDate
            val isToday = item.date == today
            val isFuture = item.date > today
            val bgColor by animateColorAsState(
                targetValue = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    else -> MaterialTheme.colorScheme.surface
                },
                label = "dayBg",
            )
            val borderColor = when {
                isSelected -> MaterialTheme.colorScheme.primary
                isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else -> tokens.hairlineBorder
            }
            val textColor = when {
                isSelected -> MaterialTheme.colorScheme.onPrimary
                isFuture -> tokens.inkMuted
                else -> MaterialTheme.colorScheme.onSurface
            }

            val tileShape = RoundedCornerShape(if (tokens.isLiquidGlass) 18.dp else 14.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .then(
                        if (tokens.isLiquidGlass && !isSelected) {
                            Modifier
                                .liquidGlassChrome(shape = tileShape, baseColor = bgColor, borderWidthDp = 1.0f)
                                .clickable { onSelectDate(item.date) }
                        } else {
                            Modifier
                                .clip(tileShape)
                                .background(bgColor)
                                .border(1.dp, borderColor, tileShape)
                                .clickable { onSelectDate(item.date) }
                        }
                    )
                    .padding(vertical = 8.dp)
                    .testTag("week_strip_day_${item.date.toIsoString()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.date.dayInitialShort(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    text = item.date.dayOfMonth.toString(),
                    style = KalaMonoMetricStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    color = textColor,
                )
                // Mini completion ring
                val primaryRingColor = MaterialTheme.colorScheme.primary
                Canvas(modifier = Modifier.size(10.dp)) {
                    val stroke = 1.8.dp.toPx()
                    val ringTrack = if (isSelected) Color.White.copy(alpha = 0.28f) else tokens.recessedSurfaceStrong
                    val ringFill = when {
                        isSelected -> Color.White
                        item.ratio >= 1f && item.scheduledCount > 0 -> tokens.sageAccent
                        else -> primaryRingColor
                    }
                    drawCircle(color = ringTrack, style = Stroke(width = stroke))
                    if (item.ratio > 0f) {
                        drawArc(
                            color = ringFill,
                            startAngle = -90f,
                            sweepAngle = 360f * item.ratio,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SyncStatusPill(
    syncState: SyncState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val (icon, label, bg, fg) = when (syncState) {
        SyncState.LocalOnly -> Quad(
            Icons.Rounded.CloudOff,
            "Lokal",
            tokens.recessedSurface,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SyncState.Syncing -> Quad(
            Icons.Rounded.CloudSync,
            "Sinkron...",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        is SyncState.Synced -> Quad(
            Icons.Rounded.CloudDone,
            "Google Sync",
            tokens.sageContainer,
            tokens.sageOnContainer,
        )
        is SyncState.Error -> Quad(
            Icons.Rounded.CloudOff,
            "Sync Tertunda",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(
                1.dp,
                if (tokens.isLiquidGlass) tokens.glassRimTop else tokens.hairlineBorder,
                RoundedCornerShape(50),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("sync_status_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = fg, modifier = Modifier.size(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
