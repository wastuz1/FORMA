package com.example.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.R

class FormaHeatmapWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataProvider.loadSnapshot(context)
        val palette = WidgetGlassPalettes.resolve(snapshot.glassStyle)

        provideContent {
            HeatmapWidgetContent(
                snapshot = snapshot,
                palette = palette,
            )
        }
    }

    @Composable
    private fun HeatmapWidgetContent(
        snapshot: FormaWidgetSnapshot,
        palette: WidgetGlassPalette,
    ) {
        val context = LocalContext.current
        val size = LocalSize.current
        val weekColumns = when {
            size.width >= 300.dp -> 12
            size.width >= 230.dp -> 10
            else -> 7
        }
        val cellSize = if (size.height >= 165.dp) 11.dp else 9.dp
        val cellsToShow = snapshot.heatmap84Days.takeLast(weekColumns * 7)
        val columns = cellsToShow.chunked(7)

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(R.dimen.forma_widget_radius)
                .background(ImageProvider(palette.backgroundRes))
                .clickable(actionStartActivity(WidgetGlassPalettes.openAppIntent(context)))
                .padding(14.dp),
        ) {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "FORMA · KONSISTENSI",
                            style = TextStyle(
                                color = ColorProvider(palette.textSecondary),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "Skor ${snapshot.consistencyScore}/100 · ${snapshot.perfectDayStreak}h sempurna",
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
                            .size(28.dp)
                            .cornerRadius(14.dp)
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

                Spacer(modifier = GlanceModifier.defaultWeight())

                // Translucent Heatmap Grid (lightweight Glance Boxes, zero bitmap memory overhead)
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(14.dp)
                        .background(ImageProvider(palette.rowBgRes))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                        verticalAlignment = Alignment.Vertical.CenterVertically,
                    ) {
                        columns.forEachIndexed { colIndex, weekDays ->
                            Column(
                                verticalAlignment = Alignment.Vertical.CenterVertically,
                            ) {
                                weekDays.forEachIndexed { rowIndex, day ->
                                    val color = palette.heatmapLevels[day.intensityLevel.coerceIn(0, 4)]
                                    Box(
                                        modifier = GlanceModifier
                                            .size(cellSize)
                                            .cornerRadius(3.dp)
                                            .background(color),
                                    ) {}
                                    if (rowIndex < weekDays.lastIndex) {
                                        Spacer(modifier = GlanceModifier.height(3.dp))
                                    }
                                }
                            }
                            if (colIndex < columns.lastIndex) {
                                Spacer(modifier = GlanceModifier.width(4.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = GlanceModifier.defaultWeight())

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Text(
                        text = "$weekColumns minggu terakhir",
                        style = TextStyle(
                            color = ColorProvider(palette.textSecondary),
                            fontSize = 10.sp,
                        ),
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                        Text(
                            text = "Kurang",
                            style = TextStyle(
                                color = ColorProvider(palette.textSecondary),
                                fontSize = 9.sp,
                            ),
                        )
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        palette.heatmapLevels.forEachIndexed { idx, lvlColor ->
                            Box(
                                modifier = GlanceModifier
                                    .size(7.dp)
                                    .cornerRadius(2.dp)
                                    .background(lvlColor),
                            ) {}
                            if (idx < palette.heatmapLevels.lastIndex) {
                                Spacer(modifier = GlanceModifier.width(2.dp))
                            }
                        }
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = "Penuh",
                            style = TextStyle(
                                color = ColorProvider(palette.textSecondary),
                                fontSize = 9.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

class FormaHeatmapWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FormaHeatmapWidget()
}
