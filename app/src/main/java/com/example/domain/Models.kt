package com.example.domain

enum class TimeOfDay(val label: String, val sortRank: Int) {
    MORNING("Pagi", 0),
    AFTERNOON("Siang", 1),
    EVENING("Malam", 2),
    ANYTIME("Kapan Saja", 3);

    companion object {
        fun fromName(raw: String?): TimeOfDay =
            entries.firstOrNull { it.name == raw } ?: ANYTIME
    }
}

enum class ScheduleType(val label: String) {
    DAILY("Setiap Hari"),
    SPECIFIC_DAYS("Hari Tertentu"),
    WEEKLY_TARGET("Target Mingguan");

    companion object {
        fun fromName(raw: String?): ScheduleType =
            entries.firstOrNull { it.name == raw } ?: DAILY
    }
}

enum class TodoPriority(val label: String) {
    NORMAL("Normal"),
    HIGH("Penting");

    companion object {
        fun fromName(raw: String?): TodoPriority =
            entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

data class Habit(
    val id: String,
    val title: String,
    val description: String = "",
    val category: String = "Rutinitas",
    val iconKey: String = "check",
    val colorKey: String = "terracotta",
    val timeOfDay: TimeOfDay = TimeOfDay.MORNING,
    val scheduleType: ScheduleType = ScheduleType.DAILY,
    /** Bitmask where bit 0 = Monday .. bit 6 = Sunday. Default 127 = all 7 days. */
    val scheduledDaysMask: Int = 127,
    val weeklyTargetCount: Int = 7,
    val targetValue: Int = 1,
    val unitLabel: String = "",
    val isArchived: Boolean = false,
    val sortOrder: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    val isQuantified: Boolean get() = targetValue > 1

    fun isScheduledOn(date: KalaDate): Boolean {
        return when (scheduleType) {
            ScheduleType.DAILY -> true
            ScheduleType.SPECIFIC_DAYS -> {
                val bit = 1 shl (date.dayOfWeek - 1)
                (scheduledDaysMask and bit) != 0
            }
            ScheduleType.WEEKLY_TARGET -> true
        }
    }

    fun scheduleSummary(): String {
        return when (scheduleType) {
            ScheduleType.DAILY -> "Setiap hari"
            ScheduleType.WEEKLY_TARGET -> "${weeklyTargetCount}x seminggu"
            ScheduleType.SPECIFIC_DAYS -> {
                val names = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                val active = names.filterIndexed { index, _ -> (scheduledDaysMask and (1 shl index)) != 0 }
                when {
                    active.size == 7 -> "Setiap hari"
                    active == listOf("Sen", "Sel", "Rab", "Kam", "Jum") -> "Hari kerja (Sen–Jum)"
                    active == listOf("Sab", "Min") -> "Akhir pekan"
                    active.isEmpty() -> "Tidak dijadwalkan"
                    else -> active.joinToString(", ")
                }
            }
        }
    }
}

data class HabitLog(
    val id: String,
    val habitId: String,
    val dateKey: String,
    val progressValue: Int,
    val isCompleted: Boolean,
    val note: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

data class DailyTodo(
    val id: String,
    val title: String,
    val dateKey: String,
    val priority: TodoPriority = TodoPriority.NORMAL,
    val isCompleted: Boolean = false,
    val note: String = "",
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

data class WeeklyReview(
    val weekKey: String,
    val reflectionNote: String = "",
    val moodRating: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

data class HabitTemplate(
    val title: String,
    val description: String,
    val category: String,
    val iconKey: String,
    val colorKey: String,
    val timeOfDay: TimeOfDay,
    val scheduleType: ScheduleType,
    val scheduledDaysMask: Int = 127,
    val weeklyTargetCount: Int = 7,
    val targetValue: Int = 1,
    val unitLabel: String = "",
)

object HabitTemplates {
    val curated = listOf(
        HabitTemplate(
            title = "Minum Air Putih",
            description = "Mulai pagi dengan segelas air sebelum kopi",
            category = "Kesehatan",
            iconKey = "water",
            colorKey = "indigo",
            timeOfDay = TimeOfDay.MORNING,
            scheduleType = ScheduleType.DAILY,
            targetValue = 8,
            unitLabel = "gelas",
        ),
        HabitTemplate(
            title = "Membaca Buku",
            description = "Fokus membaca tanpa layar ponsel",
            category = "Belajar",
            iconKey = "book",
            colorKey = "terracotta",
            timeOfDay = TimeOfDay.EVENING,
            scheduleType = ScheduleType.DAILY,
            targetValue = 20,
            unitLabel = "menit",
        ),
        HabitTemplate(
            title = "Olahraga Ringan",
            description = "Lari pagi, jalan cepat, atau mobilitas tubuh",
            category = "Kebugaran",
            iconKey = "run",
            colorKey = "sage",
            timeOfDay = TimeOfDay.MORNING,
            scheduleType = ScheduleType.WEEKLY_TARGET,
            weeklyTargetCount = 4,
            targetValue = 1,
        ),
        HabitTemplate(
            title = "Jurnal Refleksi",
            description = "Tulis tiga hal yang berjalan baik hari ini",
            category = "Ketenangan",
            iconKey = "journal",
            colorKey = "ochre",
            timeOfDay = TimeOfDay.EVENING,
            scheduleType = ScheduleType.DAILY,
            targetValue = 1,
        ),
        HabitTemplate(
            title = "Deep Work Tanpa Distraksi",
            description = "Satu blok kerja fokus penuh sebelum cek pesan",
            category = "Fokus",
            iconKey = "focus",
            colorKey = "espresso",
            timeOfDay = TimeOfDay.MORNING,
            scheduleType = ScheduleType.SPECIFIC_DAYS,
            scheduledDaysMask = 0b0011111, // Mon-Fri
            targetValue = 1,
        ),
    )
}
