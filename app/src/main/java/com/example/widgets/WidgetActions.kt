package com.example.widgets

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.example.data.local.KalaDatabase
import com.example.data.repository.HabitTrackerRepository
import com.example.notifications.FormaNotificationHelper
import com.example.notifications.ReminderSlot

object WidgetActionParams {
    val KEY_ITEM_ID = ActionParameters.Key<String>("item_id")
    val KEY_DATE_KEY = ActionParameters.Key<String>("date_key")
    val KEY_DELTA = ActionParameters.Key<Int>("delta")
}

class ToggleHabitFromWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val habitId = parameters[WidgetActionParams.KEY_ITEM_ID] ?: return
        val dateKey = parameters[WidgetActionParams.KEY_DATE_KEY] ?: return
        val appContext = context.applicationContext
        val dao = KalaDatabase.getInstance(appContext).kalaDao()
        val habit = dao.getHabitById(habitId)?.toDomain() ?: return
        val repo = HabitTrackerRepository(appContext)
        repo.toggleOrUpdateHabitProgress(
            habit = habit,
            dateKey = dateKey,
            notifyWidgets = false,
        )
        FormaWidgetUpdater.refreshAll(appContext)
        FormaNotificationHelper.cancelSlotNotification(appContext, ReminderSlot.NIGHT_RECAP)
    }
}

class StepHabitFromWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val habitId = parameters[WidgetActionParams.KEY_ITEM_ID] ?: return
        val dateKey = parameters[WidgetActionParams.KEY_DATE_KEY] ?: return
        val delta = parameters[WidgetActionParams.KEY_DELTA] ?: 1
        val appContext = context.applicationContext
        val dao = KalaDatabase.getInstance(appContext).kalaDao()
        val habit = dao.getHabitById(habitId)?.toDomain() ?: return
        val existingLog = dao.getHabitLogById("${habit.id}_$dateKey")
        val current = existingLog?.progressValue ?: 0
        val next = (current + delta).coerceIn(0, maxOf(habit.targetValue * 3, 100))
        val repo = HabitTrackerRepository(appContext)
        repo.toggleOrUpdateHabitProgress(
            habit = habit,
            dateKey = dateKey,
            newProgress = next,
            notifyWidgets = false,
        )
        FormaWidgetUpdater.refreshAll(appContext)
    }
}

class ToggleTodoFromWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val todoId = parameters[WidgetActionParams.KEY_ITEM_ID] ?: return
        val appContext = context.applicationContext
        val repo = HabitTrackerRepository(appContext)
        repo.toggleTodoCompleted(todoId, notifyWidgets = false)
        FormaWidgetUpdater.refreshAll(appContext)
        FormaNotificationHelper.cancelSlotNotification(appContext, ReminderSlot.NIGHT_RECAP)
    }
}

class RefreshWidgetsAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        FormaWidgetUpdater.refreshAll(context.applicationContext)
    }
}
