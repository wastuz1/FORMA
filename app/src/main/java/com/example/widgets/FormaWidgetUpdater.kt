package com.example.widgets

import android.content.Context
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object FormaWidgetUpdater {

    private val updaterScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        runCatching { FormaMomentumWidget().updateAll(appContext) }
        runCatching { FormaChecklistWidget().updateAll(appContext) }
        runCatching { FormaHeatmapWidget().updateAll(appContext) }
        runCatching { FormaFocusWidget().updateAll(appContext) }
    }

    fun refreshAllAsync(context: Context) {
        val appContext = context.applicationContext
        updaterScope.launch {
            refreshAll(appContext)
        }
    }
}
