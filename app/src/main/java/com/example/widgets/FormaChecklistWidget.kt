package com.example.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.R
import com.example.domain.TodoPriority

private sealed interface ChecklistRow {
    val stableId: Long

    data class TodoRow(
        val id: String,
        val title: String,
        val isCompleted: Boolean,
        val isHighPriority: Boolean,
    ) : ChecklistRow {
        override val stableId: Long = ("todo_${id}_$isCompleted").hashCode().toLong()
    }

    data class HabitRow(
        val item: WidgetHabitItem,
    ) : ChecklistRow {
        override val stableId: Long = ("habit_${item.habit.id}_${item.isCompleted}").hashCode().toLong()
    }
}

class FormaChecklistWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialSnapshot = WidgetDataProvider.loadSnapshot(context)
        val snapshotFlow = WidgetDataProvider.observeSnapshot(context)

        provideContent {
            val prefs = currentState<Preferences>()
            @Suppress("UNUSED_VARIABLE")
            val revision = prefs[FormaWidgetUpdater.KEY_REVISION] ?: 0L
            val snapshot by snapshotFlow.collectAsState(initial = initialSnapshot)
            val palette = WidgetGlassPalettes.resolve(snapshot.glassStyle)

            val rows = remember(snapshot.todosToday, snapshot.scheduledHabits) {
                buildList<ChecklistRow> {
                    // Pending items at the top
                    snapshot.todosToday
                        .filter { !it.isCompleted }
                        .forEach {
                            add(
                                ChecklistRow.TodoRow(
                                    id = it.id,
                                    title = it.title,
                                    isCompleted = false,
                                    isHighPriority = it.priority == TodoPriority.HIGH,
                                )
                            )
                        }
                    snapshot.scheduledHabits
                        .filter { !it.isCompleted }
                        .forEach { add(ChecklistRow.HabitRow(it)) }

                    // Checked items automatically move to the bottom
                    snapshot.todosToday
                        .filter { it.isCompleted }
                        .forEach {
                            add(
                                ChecklistRow.TodoRow(
                                    id = it.id,
                                    title = it.title,
                                    isCompleted = true,
                                    isHighPriority = it.priority == TodoPriority.HIGH,
                                )
                            )
                        }
                    snapshot.scheduledHabits
                        .filter { it.isCompleted }
                        .forEach { add(ChecklistRow.HabitRow(it)) }
                }
            }

            ChecklistWidgetContent(
                snapshot = snapshot,
                palette = palette,
                rows = rows,
            )
        }
    }

    @Composable
    private fun ChecklistWidgetContent(
        snapshot: FormaWidgetSnapshot,
        palette: WidgetGlassPalette,
        rows: List<ChecklistRow>,
    ) {
        val context = LocalContext.current

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(R.dimen.forma_widget_radius)
                .background(ImageProvider(palette.backgroundRes))
                .padding(14.dp),
        ) {
            Column(modifier = GlanceModifier.fillMaxSize()) {
                // Header bar
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .clickable(actionStartActivity(WidgetGlassPalettes.openAppIntent(context))),
                    ) {
                        Text(
                            text = "FORMA · HARI INI",
                            style = TextStyle(
                                color = ColorProvider(palette.textSecondary),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "${snapshot.completedItems}/${snapshot.totalItems} agenda selesai",
                            style = TextStyle(
                                color = ColorProvider(palette.textPrimary),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }

                    Row(
                        modifier = GlanceModifier
                            .cornerRadius(16.dp)
                            .background(ImageProvider(palette.pillBgRes))
                            .clickable(
                                actionStartActivity(
                                    WidgetGlassPalettes.openAppIntent(context, openQuickAddTodo = true)
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Vertical.CenterVertically,
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_add),
                            contentDescription = "Tambah tugas cepat",
                            colorFilter = ColorFilter.tint(ColorProvider(palette.textPrimary)),
                            modifier = GlanceModifier.size(14.dp),
                        )
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = "Tugas",
                            style = TextStyle(
                                color = ColorProvider(palette.textPrimary),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(10.dp))

                if (rows.isEmpty()) {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .cornerRadius(14.dp)
                            .background(ImageProvider(palette.rowBgRes))
                            .clickable(
                                actionStartActivity(
                                    WidgetGlassPalettes.openAppIntent(context, openQuickAddTodo = true)
                                )
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Belum ada kebiasaan atau tugas hari ini. Ketuk + Tugas untuk mulai.",
                            style = TextStyle(
                                color = ColorProvider(palette.textSecondary),
                                fontSize = 12.sp,
                            ),
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = GlanceModifier.fillMaxSize(),
                    ) {
                        items(items = rows, itemId = { it.stableId }) { row ->
                            Column(modifier = GlanceModifier.fillMaxWidth()) {
                                when (row) {
                                    is ChecklistRow.TodoRow -> TodoChecklistItem(
                                        row = row,
                                        palette = palette,
                                    )

                                    is ChecklistRow.HabitRow -> HabitChecklistItem(
                                        item = row.item,
                                        dateKey = snapshot.todayKey,
                                        palette = palette,
                                    )
                                }
                                Spacer(modifier = GlanceModifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun TodoChecklistItem(
        row: ChecklistRow.TodoRow,
        palette: WidgetGlassPalette,
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(14.dp)
                .background(ImageProvider(if (row.isCompleted) palette.rowDoneBgRes else palette.rowBgRes))
                .clickable(
                    actionRunCallback<ToggleTodoFromWidgetAction>(
                        actionParametersOf(WidgetActionParams.KEY_ITEM_ID to row.id)
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(22.dp)
                    .background(
                        ImageProvider(
                            if (row.isCompleted) palette.checkTodoCheckedBgRes
                            else palette.checkUncheckedBgRes
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (row.isCompleted) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_check),
                        contentDescription = "Selesai",
                        colorFilter = ColorFilter.tint(ColorProvider(Color.White)),
                        modifier = GlanceModifier.size(14.dp),
                    )
                }
            }

            Spacer(modifier = GlanceModifier.width(10.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = row.title,
                    style = TextStyle(
                        color = ColorProvider(if (row.isCompleted) palette.textSecondary else palette.textPrimary),
                        fontSize = 13.sp,
                        fontWeight = if (row.isCompleted) FontWeight.Normal else FontWeight.Medium,
                        textDecoration = if (row.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = when {
                        row.isCompleted -> "Tugas · Selesai"
                        row.isHighPriority -> "Tugas · Prioritas Penting"
                        else -> "Tugas harian"
                    },
                    style = TextStyle(
                        color = ColorProvider(
                            when {
                                row.isCompleted -> palette.accentSage
                                row.isHighPriority -> palette.accentTerracotta
                                else -> palette.textSecondary
                            }
                        ),
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
    }

    @Composable
    private fun HabitChecklistItem(
        item: WidgetHabitItem,
        dateKey: String,
        palette: WidgetGlassPalette,
    ) {
        val habit = item.habit
        val target = habit.targetValue.coerceAtLeast(1)

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(14.dp)
                .background(ImageProvider(if (item.isCompleted) palette.rowDoneBgRes else palette.rowBgRes))
                .clickable(
                    actionRunCallback<ToggleHabitFromWidgetAction>(
                        actionParametersOf(
                            WidgetActionParams.KEY_ITEM_ID to habit.id,
                            WidgetActionParams.KEY_DATE_KEY to dateKey,
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(22.dp)
                    .background(
                        ImageProvider(
                            if (item.isCompleted) palette.checkHabitCheckedBgRes
                            else palette.checkUncheckedBgRes
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (item.isCompleted) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_check),
                        contentDescription = "Selesai",
                        colorFilter = ColorFilter.tint(ColorProvider(Color.White)),
                        modifier = GlanceModifier.size(14.dp),
                    )
                }
            }

            Spacer(modifier = GlanceModifier.width(10.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = habit.title,
                    style = TextStyle(
                        color = ColorProvider(if (item.isCompleted) palette.textSecondary else palette.textPrimary),
                        fontSize = 13.sp,
                        fontWeight = if (item.isCompleted) FontWeight.Normal else FontWeight.Medium,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    maxLines = 1,
                )
                val subtitle = when {
                    item.isCompleted && habit.isQuantified -> {
                        val unit = if (habit.unitLabel.isNotBlank()) " ${habit.unitLabel}" else ""
                        "$target/$target$unit · Selesai"
                    }
                    item.isCompleted -> "Selesai · ${item.currentStreak}h streak"
                    habit.isQuantified -> {
                        val unit = if (habit.unitLabel.isNotBlank()) " ${habit.unitLabel}" else ""
                        "${item.progressValue}/$target$unit · Ketuk untuk selesai"
                    }
                    else -> "${habit.timeOfDay.label} · ${item.currentStreak}h streak"
                }
                Text(
                    text = subtitle,
                    style = TextStyle(
                        color = ColorProvider(
                            if (item.isCompleted) palette.accentSage else palette.textSecondary
                        ),
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

class FormaChecklistWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FormaChecklistWidget()
}
