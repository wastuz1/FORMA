package com.example.notifications

import com.example.data.local.ReminderSettings

enum class ReminderSlot(
    val title: String,
    val description: String,
    val notificationId: Int,
    val requestCode: Int,
) {
    MORNING(
        title = "Rutinitas Pagi",
        description = "Kebiasaan pagi & tugas prioritas",
        notificationId = 4101,
        requestCode = 7101,
    ),
    AFTERNOON(
        title = "Cek Siang",
        description = "Kebiasaan siang & tugas yang tertunda",
        notificationId = 4102,
        requestCode = 7102,
    ),
    EVENING(
        title = "Rutinitas Malam",
        description = "Kebiasaan malam menjelang istirahat",
        notificationId = 4103,
        requestCode = 7103,
    ),
    NIGHT_RECAP(
        title = "Rekap Malam",
        description = "Semua kebiasaan & to-do hari ini yang terlewat",
        notificationId = 4104,
        requestCode = 7104,
    );

    fun isEnabled(settings: ReminderSettings): Boolean = when (this) {
        MORNING -> settings.masterEnabled && settings.morningEnabled
        AFTERNOON -> settings.masterEnabled && settings.afternoonEnabled
        EVENING -> settings.masterEnabled && settings.eveningEnabled
        NIGHT_RECAP -> settings.masterEnabled && settings.nightRecapEnabled
    }

    fun minutesFromMidnight(settings: ReminderSettings): Int = when (this) {
        MORNING -> settings.morningMinutes
        AFTERNOON -> settings.afternoonMinutes
        EVENING -> settings.eveningMinutes
        NIGHT_RECAP -> settings.nightRecapMinutes
    }

    companion object {
        fun fromName(raw: String?): ReminderSlot =
            entries.firstOrNull { it.name == raw } ?: NIGHT_RECAP

        fun formatMinutes(minutes: Int): String {
            val h = (minutes / 60).coerceIn(0, 23)
            val m = (minutes % 60).coerceIn(0, 59)
            return "%02d:%02d".format(h, m)
        }
    }
}
