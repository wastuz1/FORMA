package com.example.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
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
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.R

class FormaMomentumWidget : GlanceAppWidget() {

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
            val ringColor = if (snapshot.totalItems > 0 && snapshot.remainingItems == 0) {
                palette.accentSage
            } else {
                palette.accentTerracotta
            }
            val ringBitmap = remember(snapshot.progressFraction, snapshot.remainingItems, snapshot.glassStyle) {
                WidgetGlassPalettes.renderProgressRingBitmap(
                    fraction = snapshot.progressFraction,
                    sizePx = 116,
                    strokeWidthPx = 13f,
                    activeColor = ringColor,
                    trackColor = palette.ringTrack,
                )
            }

            MomentumWidgetContent(
                snapshot = snapshot,
                palette = palette,
                ringBitmap = ringBitmap,
            )
        }
    }

    @Composable
    private fun MomentumWidgetContent(
        snapshot: FormaWidgetSnapshot,
        palette: WidgetGlassPalette,
        ringBitmap: android.graphics.Bitmap,
    ) {
        val context = LocalContext.current
        val size = LocalSize.current
        val isWide = size.width >= 200.dp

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
                    Text(
                        text = "FORMA",
                        style = TextStyle(
                            color = ColorProvider(palette.textSecondary),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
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

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Box(
                        modifier = GlanceModifier.size(62.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            provider = ImageProvider(ringBitmap),
                            contentDescription = "Progres ${snapshot.progressPercent}%",
                            modifier = GlanceModifier.size(62.dp),
                        )
                        Text(
                            text = "${snapshot.progressPercent}%",
                            style = TextStyle(
                                color = ColorProvider(palette.textPrimary),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }

                    if (isWide) {
                        Spacer(modifier = GlanceModifier.width(12.dp))
                        Column(
                            modifier = GlanceModifier.defaultWeight(),
                            verticalAlignment = Alignment.Vertical.CenterVertically,
                        ) {
                            Text(
                                text = if (snapshot.totalItems == 0) "Belum ada jadwal"
                                else if (snapshot.remainingItems == 0) "Semua tuntas!"
                                else "${snapshot.remainingItems} item tersisa",
                                style = TextStyle(
                                    color = ColorProvider(palette.textPrimary),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                            Spacer(modifier = GlanceModifier.height(3.dp))
                            Text(
                                text = "${snapshot.completedHabitsCount}/${snapshot.totalHabitsCount} kebiasaan · ${snapshot.completedTodosCount}/${snapshot.totalTodosCount} tugas",
                                style = TextStyle(
                                    color = ColorProvider(palette.textSecondary),
                                    fontSize = 11.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(modifier = GlanceModifier.defaultWeight())

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    if (!isWide) {
                        Text(
                            text = if (snapshot.totalItems == 0) "Siap mulai"
                            else "${snapshot.completedItems}/${snapshot.totalItems} selesai",
                            style = TextStyle(
                                color = ColorProvider(palette.textPrimary),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                    } else {
                        Text(
                            text = snapshot.today.formatShortDayMonth(),
                            style = TextStyle(
                                color = ColorProvider(palette.textSecondary),
                                fontSize = 11.sp,
                            ),
                        )
                    }
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Row(
                        modifier = GlanceModifier
                            .cornerRadius(12.dp)
                            .background(ImageProvider(palette.pillBgRes))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.Vertical.CenterVertically,
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_flame),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(ColorProvider(palette.accentOchre)),
                            modifier = GlanceModifier.size(12.dp),
                        )
                        Spacer(modifier = GlanceModifier.width(3.dp))
                        Text(
                            text = "${snapshot.perfectDayStreak}h",
                            style = TextStyle(
                                color = ColorProvider(palette.textPrimary),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

class FormaMomentumWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FormaMomentumWidget()
}
