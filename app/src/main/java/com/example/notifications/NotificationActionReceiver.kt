package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.KalaDatabase
import com.example.data.repository.HabitTrackerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_MARK_COMPLETE) return

        val itemType = intent.getStringExtra(EXTRA_ITEM_TYPE) ?: return
        val itemId = intent.getStringExtra(EXTRA_ITEM_ID) ?: return
        val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: return
        val slot = ReminderSlot.fromName(intent.getStringExtra(EXTRA_SLOT_NAME))

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = HabitTrackerRepository(appContext)
                val dao = KalaDatabase.getInstance(appContext).kalaDao()

                when (itemType) {
                    FormaNotificationHelper.TYPE_TODO -> {
                        val todo = dao.getTodoById(itemId)
                        if (todo != null && !todo.isCompleted) {
                            repo.toggleTodoCompleted(itemId)
                        }
                    }

                    FormaNotificationHelper.TYPE_HABIT -> {
                        val habit = dao.getHabitById(itemId)?.toDomain()
                        if (habit != null) {
                            repo.toggleOrUpdateHabitProgress(
                                habit = habit,
                                dateKey = dateKey,
                                newProgress = habit.targetValue,
                            )
                        }
                    }
                }

                // Re-evaluate remaining items for this slot so notification stays accurate or closes
                FormaNotificationHelper.evaluateAndPostNotification(
                    context = appContext,
                    slot = slot,
                    forcePreviewIfEmpty = false,
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_COMPLETE = "com.example.notifications.ACTION_MARK_COMPLETE"
        const val EXTRA_ITEM_TYPE = "extra_item_type"
        const val EXTRA_ITEM_ID = "extra_item_id"
        const val EXTRA_DATE_KEY = "extra_date_key"
        const val EXTRA_SLOT_NAME = "extra_slot_name"
    }
}
