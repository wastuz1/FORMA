package com.example.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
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
import com.example.data.local.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FormaFocusWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = runCatching {
            GlanceAppWidgetManager(context).getAppWidgetId(id)
        }.getOrNull()
        val initialSnapshot = WidgetDataProvider.loadSnapshot(context, appWidgetId = appWidgetId)
        val snapshotFlow = WidgetDataProvider.observeSnapshot(context, appWidgetId = appWidgetId)

        provideContent {
            val prefs = currentState<Preferences>()
            @Suppress("UNUSED_VARIABLE")
            val revision = prefs[FormaWidgetUpdater.KEY_REVISION] ?: 0L
            val snapshot by snapshotFlow.collectAsState(initial = initialSnapshot)
            val palette = WidgetGlassPalettes.resolve(snapshot.glassStyle)

            FocusWidgetContent(
                snapshot = snapshot,
                palette = palette,
            )
        }
    }

    @Composable
    private fun FocusWidgetContent(
        snapshot: FormaWidgetSnapshot,
        palette: WidgetGlassPalette,
    ) {
        val context = LocalContext.current
        val size = LocalSize.current
        val focus = snapshot.focusHabit
        val isTall = size.height >= 100.dp

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(R.dimen.forma_widget_radius)
                .background(ImageProvider(palette.backgroundRes))
                .clickable(actionStartActivity(WidgetGlassPalettes.openAppIntent(context)))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            if (focus == null) {
                Row(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "FORMA · FOKUS",
                            style = TextStyle(
                                color = ColorProvider(palette.textSecondary),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "Buat kebiasaan pertama",
                            style = TextStyle(
                                color = ColorProvider(palette.textPrimary),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                    Box(
                        modifier = GlanceModifier
                            .size(30.dp)
                            .cornerRadius(15.dp)
                            .background(ImageProvider(palette.pillBgRes))
                            .clickable(
                                actionStartActivity(
                                    WidgetGlassPalettes.openAppIntent(context, openQuickAddTodo = true)
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_add),
                            contentDescription = "Tambah tugas cepat",
                            colorFilter = ColorFilter.tint(ColorProvider(palette.textPrimary)),
                            modifier = GlanceModifier.size(16.dp),
                        )
                    }
                }
            } else {
                val habit = focus.habit
                val target = habit.targetValue.coerceAtLeast(1)

                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    if (isTall) {
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Vertical.CenterVertically,
                        ) {
                            Text(
                                text = "FOKUS FORMA",
                                style = TextStyle(
                                    color = ColorProvider(palette.textSecondary),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(modifier = GlanceModifier.defaultWeight())
                            Box(
                                modifier = GlanceModifier
                                    .size(26.dp)
                                    .cornerRadius(13.dp)
                                    .background(ImageProvider(palette.pillBgRes))
                                    .clickable(
                                        actionStartActivity(
                                            WidgetGlassPalettes.openAppIntent(context, openQuickAddTodo = true)
                                        )
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    provider = ImageProvider(R.drawable.ic_widget_add),
                                    contentDescription = "Tambah tugas cepat",
                                    colorFilter = ColorFilter.tint(ColorProvider(palette.textPrimary)),
                                    modifier = GlanceModifier.size(14.dp),
                                )
                            }
                        }
                        Spacer(modifier = GlanceModifier.height(6.dp))
                    }

                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .clickable(
                                actionRunCallback<ToggleHabitFromWidgetAction>(
                                    actionParametersOf(
                                        WidgetActionParams.KEY_ITEM_ID to habit.id,
                                        WidgetActionParams.KEY_DATE_KEY to snapshot.todayKey,
                                    )
                                )
                            ),
                        verticalAlignment = Alignment.Vertical.CenterVertically,
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(32.dp)
                                .background(
                                    ImageProvider(
                                        if (focus.isCompleted) palette.checkTodoCheckedBgRes
                                        else palette.checkUncheckedBgRes
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (focus.isCompleted) {
                                Image(
                                    provider = ImageProvider(R.drawable.ic_widget_check),
                                    contentDescription = "Selesai",
                                    colorFilter = ColorFilter.tint(ColorProvider(Color.White)),
                                    modifier = GlanceModifier.size(18.dp),
                                )
                            }
                        }

                        Spacer(modifier = GlanceModifier.width(10.dp))

                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = habit.title,
                                style = TextStyle(
                                    color = ColorProvider(
                                        if (focus.isCompleted) palette.textSecondary else palette.textPrimary
                                    ),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (focus.isCompleted) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    },
                                ),
                                maxLines = 1,
                            )
                            val sub = when {
                                focus.isCompleted && habit.isQuantified -> {
                                    val unit = if (habit.unitLabel.isNotBlank()) " ${habit.unitLabel}" else ""
                                    "$target/$target$unit · Tuntas"
                                }
                                focus.isCompleted -> "Tuntas · ${focus.currentStreak}h streak"
                                habit.isQuantified -> {
                                    val unit = if (habit.unitLabel.isNotBlank()) " ${habit.unitLabel}" else ""
                                    "${focus.progressValue}/$target$unit · ${focus.currentStreak}h"
                                }
                                else -> "Belum · ${focus.currentStreak}h streak"
                            }
                            Text(
                                text = sub,
                                style = TextStyle(
                                    color = ColorProvider(
                                        if (focus.isCompleted) palette.accentSage else palette.textSecondary
                                    ),
                                    fontSize = 11.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

class FormaFocusWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FormaFocusWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val prefs = UserPreferencesDataStore(context.applicationContext)
        CoroutineScope(Dispatchers.IO).launch {
            appWidgetIds.forEach { prefs.removeFocusHabitForWidget(it) }
        }
    }
}
