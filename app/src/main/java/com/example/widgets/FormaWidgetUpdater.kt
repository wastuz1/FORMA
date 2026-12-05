package com.example.widgets

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object FormaWidgetUpdater {

    val KEY_REVISION = longPreferencesKey("widget_revision")

    private val updaterScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshMutex = Mutex()

    suspend fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        refreshMutex.withLock {
            val revision = System.nanoTime()
            val manager = GlanceAppWidgetManager(appContext)
            updateWidgetType(appContext, manager, FormaMomentumWidget(), revision)
            updateWidgetType(appContext, manager, FormaChecklistWidget(), revision)
            updateWidgetType(appContext, manager, FormaHeatmapWidget(), revision)
            updateWidgetType(appContext, manager, FormaFocusWidget(), revision)
        }
    }

    private suspend fun updateWidgetType(
        appContext: Context,
        manager: GlanceAppWidgetManager,
        widget: GlanceAppWidget,
        revision: Long,
    ) {
        runCatching {
            val ids = manager.getGlanceIds(widget.javaClass)
            ids.forEach { glanceId ->
                runCatching {
                    updateAppWidgetState(appContext, glanceId) { prefs ->
                        prefs[KEY_REVISION] = revision
                    }
                    widget.update(appContext, glanceId)
                }
            }
        }
    }

    fun refreshAllAsync(context: Context) {
        val appContext = context.applicationContext
        updaterScope.launch {
            refreshAll(appContext)
        }
    }
}
