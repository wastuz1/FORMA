package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.ReminderSettings
import java.util.Calendar

object FormaAlarmScheduler {

    fun rescheduleAll(context: Context, settings: ReminderSettings) {
        ReminderSlot.entries.forEach { slot ->
            if (slot.isEnabled(settings)) {
                scheduleSlot(context, slot, slot.minutesFromMidnight(settings))
            } else {
                cancelSlot(context, slot)
            }
        }
    }

    fun scheduleSlot(context: Context, slot: ReminderSlot, minutesFromMidnight: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildAlarmPendingIntent(context, slot)

        val hour = (minutesFromMidnight / 60).coerceIn(0, 23)
        val minute = (minutesFromMidnight % 60).coerceIn(0, 59)

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis + 15_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            target.timeInMillis,
            pendingIntent,
        )
    }

    fun cancelSlot(context: Context, slot: ReminderSlot) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildAlarmPendingIntent(context, slot)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun buildAlarmPendingIntent(context: Context, slot: ReminderSlot): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_SLOT_NAME, slot.name)
        }
        return PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
