package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val slot = ReminderSlot.fromName(intent.getStringExtra(EXTRA_SLOT_NAME))

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = UserPreferencesDataStore(appContext).reminderSettings.first()
                if (slot.isEnabled(settings)) {
                    FormaNotificationHelper.evaluateAndPostNotification(
                        context = appContext,
                        slot = slot,
                        forcePreviewIfEmpty = false,
                    )
                    FormaAlarmScheduler.scheduleSlot(
                        context = appContext,
                        slot = slot,
                        minutesFromMidnight = slot.minutesFromMidnight(settings),
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_SLOT_NAME = "extra_slot_name"
    }
}
