package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.KalaDatabase
import com.example.domain.DailyTodo
import com.example.domain.Habit
import com.example.domain.KalaDate
import com.example.domain.TimeOfDay
import com.example.domain.TodoPriority

object FormaNotificationHelper {

    const val CHANNEL_ID = "forma_reminders"
    private const val CHANNEL_NAME = "Pengingat Rutinitas & Tugas"
    private const val CHANNEL_DESC = "Pengingat jam rutin (Pagi, Siang, Malam) dan rekap malam FORMA jika ada item belum selesai."
    private const val TERRACOTTA_ARGB = 0xFFC2593F.toInt()

    sealed interface PendingItem {
        val id: String
        val displayTitle: String
        val summaryLine: String
        val itemType: String

        data class PendingTodo(val todo: DailyTodo) : PendingItem {
            override val id: String = todo.id
            override val displayTitle: String = todo.title
            override val summaryLine: String =
                if (todo.priority == TodoPriority.HIGH) "• [Penting] ${todo.title}" else "• [Tugas] ${todo.title}"
            override val itemType: String = TYPE_TODO
        }

        data class PendingHabit(val habit: Habit, val currentProgress: Int) : PendingItem {
            override val id: String = habit.id
            override val displayTitle: String = habit.title
            override val summaryLine: String = if (habit.isQuantified) {
                val unit = if (habit.unitLabel.isNotBlank()) " ${habit.unitLabel}" else ""
                "• ${habit.title} ($currentProgress/${habit.targetValue}$unit)"
            } else {
                "• ${habit.title}"
            }
            override val itemType: String = TYPE_HABIT
        }
    }

    const val TYPE_TODO = "TODO"
    const val TYPE_HABIT = "HABIT"

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = CHANNEL_DESC
                    enableLights(true)
                    lightColor = TERRACOTTA_ARGB
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    suspend fun evaluateAndPostNotification(
        context: Context,
        slot: ReminderSlot,
        forcePreviewIfEmpty: Boolean = false,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val today = KalaDate.today()
        val todayKey = today.toIsoString()
        val dao = KalaDatabase.getInstance(context).kalaDao()

        val activeHabits = dao.getAllHabitsRaw()
            .filter { it.deletedAtMillis == null && !it.isArchived }
            .map { it.toDomain() }
        val logsMap = dao.getAllHabitLogsRaw()
            .filter { it.dateKey == todayKey }
            .associateBy { it.habitId }
        val todosToday = dao.getAllTodosRaw()
            .filter { it.deletedAtMillis == null && it.dateKey == todayKey && !it.isCompleted }
            .map { it.toDomain() }
            .sortedByDescending { it.priority == TodoPriority.HIGH }

        val scheduledToday = activeHabits.filter { it.isScheduledOn(today) }

        val pendingHabits = scheduledToday.filter { habit ->
            val log = logsMap[habit.id]
            log == null || !log.isCompleted
        }

        val slotFilteredHabits = when (slot) {
            ReminderSlot.MORNING -> pendingHabits.filter {
                it.timeOfDay == TimeOfDay.MORNING || it.timeOfDay == TimeOfDay.ANYTIME
            }.ifEmpty { pendingHabits }

            ReminderSlot.AFTERNOON -> pendingHabits.filter {
                it.timeOfDay == TimeOfDay.AFTERNOON || it.timeOfDay == TimeOfDay.MORNING || it.timeOfDay == TimeOfDay.ANYTIME
            }.ifEmpty { pendingHabits }

            ReminderSlot.EVENING -> pendingHabits.filter {
                it.timeOfDay == TimeOfDay.EVENING || it.timeOfDay == TimeOfDay.ANYTIME
            }.ifEmpty { pendingHabits }

            ReminderSlot.NIGHT_RECAP -> pendingHabits
        }

        val slotTodos = when (slot) {
            ReminderSlot.MORNING -> todosToday.filter { it.priority == TodoPriority.HIGH }.ifEmpty { todosToday.take(2) }
            ReminderSlot.AFTERNOON -> todosToday
            ReminderSlot.EVENING -> todosToday
            ReminderSlot.NIGHT_RECAP -> todosToday
        }

        val pendingItems = buildList<PendingItem> {
            slotTodos.forEach { add(PendingItem.PendingTodo(it)) }
            slotFilteredHabits.forEach { habit ->
                val progress = logsMap[habit.id]?.progressValue ?: 0
                add(PendingItem.PendingHabit(habit, progress))
            }
        }

        val nm = NotificationManagerCompat.from(context)

        if (pendingItems.isEmpty()) {
            nm.cancel(slot.notificationId)
            if (!forcePreviewIfEmpty) return false

            val openIntent = buildOpenAppPendingIntent(context, slot.requestCode + 50)
            val previewNotification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_forma)
                .setColor(TERRACOTTA_ARGB)
                .setContentTitle("FORMA · Semua target hari ini tuntas")
                .setContentText("Bagus! Belum ada to-do atau kebiasaan tertunda. Pengingat akan tampil otomatis jika ada item yang lupa dikerjakan.")
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(
                        "Bagus! Belum ada to-do atau kebiasaan tertunda saat ini. Saat ada tugas atau kebiasaan yang belum selesai pada jam rutin, FORMA akan mengirim ringkasan dengan tombol Tandai Selesai di sini."
                    )
                )
                .setContentIntent(openIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()

            try {
                nm.notify(slot.notificationId, previewNotification)
                return true
            } catch (_: SecurityException) {
                return false
            }
        }

        val openIntent = buildOpenAppPendingIntent(context, slot.requestCode + 50)
        val topItem = pendingItems.first()
        val shortLabel = topItem.displayTitle.take(18) + if (topItem.displayTitle.length > 18) "…" else ""

        val markDoneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_COMPLETE
            putExtra(NotificationActionReceiver.EXTRA_ITEM_TYPE, topItem.itemType)
            putExtra(NotificationActionReceiver.EXTRA_ITEM_ID, topItem.id)
            putExtra(NotificationActionReceiver.EXTRA_DATE_KEY, todayKey)
            putExtra(NotificationActionReceiver.EXTRA_SLOT_NAME, slot.name)
        }
        val markDonePendingIntent = PendingIntent.getBroadcast(
            context,
            slot.requestCode + 100,
            markDoneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = when (slot) {
            ReminderSlot.NIGHT_RECAP -> "Rekap Malam FORMA · ${pendingItems.size} item tertunda"
            else -> "${slot.title} · ${pendingItems.size} agenda menunggu"
        }

        val contentText = if (pendingItems.size == 1) {
            "Belum selesai: ${topItem.displayTitle}"
        } else {
            "${topItem.displayTitle} dan ${pendingItems.size - 1} lainnya belum selesai"
        }

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle(title)
            .setSummaryText("Ketuk Tandai Selesai untuk centang cepat")
        pendingItems.take(5).forEach { inboxStyle.addLine(it.summaryLine) }
        if (pendingItems.size > 5) {
            inboxStyle.addLine("+ ${pendingItems.size - 5} item lainnya di FORMA")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_forma)
            .setColor(TERRACOTTA_ARGB)
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(inboxStyle)
            .setContentIntent(openIntent)
            .addAction(0, "Tandai Selesai: $shortLabel", markDonePendingIntent)
            .addAction(0, "Buka FORMA", openIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        return try {
            nm.notify(slot.notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun cancelSlotNotification(context: Context, slot: ReminderSlot) {
        NotificationManagerCompat.from(context).cancel(slot.notificationId)
    }

    private fun buildOpenAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
