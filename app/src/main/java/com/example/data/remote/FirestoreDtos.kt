package com.example.data.remote

import androidx.annotation.Keep
import com.example.data.local.DailyTodoEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.WeeklyReviewEntity
import com.example.domain.ScheduleType
import com.example.domain.TimeOfDay
import com.example.domain.TodoPriority
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class HabitDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String? = null,
    val category: String = "Rutinitas",
    val iconKey: String = "check",
    val colorKey: String = "terracotta",
    val timeOfDay: String = TimeOfDay.ANYTIME.name,
    val scheduleType: String = ScheduleType.DAILY.name,
    val scheduledDaysMask: Long = 127L,
    val weeklyTargetCount: Long = 7L,
    val targetValue: Long = 1L,
    val unitLabel: String = "",
    val archived: Boolean = false,
    val sortOrder: Long = 0L,
    val clientUpdatedAt: Long = 0L,
    val deletedAtMillis: Long? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun toEntity(): HabitEntity {
        val createdMs = createdAt?.toDate()?.time ?: clientUpdatedAt
        return HabitEntity(
            id = id,
            title = title,
            description = description.orEmpty(),
            category = category.ifBlank { "Rutinitas" },
            iconKey = iconKey.ifBlank { "check" },
            colorKey = colorKey.ifBlank { "terracotta" },
            timeOfDay = TimeOfDay.fromName(timeOfDay).name,
            scheduleType = ScheduleType.fromName(scheduleType).name,
            scheduledDaysMask = scheduledDaysMask.toInt().coerceIn(0, 127),
            weeklyTargetCount = weeklyTargetCount.toInt().coerceIn(1, 7),
            targetValue = targetValue.toInt().coerceIn(1, 10000),
            unitLabel = unitLabel.take(30),
            isArchived = archived,
            sortOrder = sortOrder.toInt().coerceIn(0, 100000),
            createdAtMillis = createdMs,
            updatedAtMillis = clientUpdatedAt,
            deletedAtMillis = deletedAtMillis,
            pendingSync = false,
            remoteKnown = true,
        )
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun toCreateMap(uid: String, entity: HabitEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to entity.title.trim().take(100).ifBlank { "Kebiasaan" },
                "description" to entity.description.trim().take(300).takeIf { it.isNotEmpty() },
                "category" to entity.category.trim().take(40).ifBlank { "Rutinitas" },
                "iconKey" to entity.iconKey.trim().take(40).ifBlank { "check" },
                "colorKey" to entity.colorKey.trim().take(30).ifBlank { "terracotta" },
                "timeOfDay" to TimeOfDay.fromName(entity.timeOfDay).name,
                "scheduleType" to ScheduleType.fromName(entity.scheduleType).name,
                "scheduledDaysMask" to entity.scheduledDaysMask.coerceIn(0, 127),
                "weeklyTargetCount" to entity.weeklyTargetCount.coerceIn(1, 7),
                "targetValue" to entity.targetValue.coerceIn(1, 10000),
                "unitLabel" to entity.unitLabel.trim().take(30),
                "archived" to entity.isArchived,
                "sortOrder" to entity.sortOrder.coerceIn(0, 100000),
                "clientUpdatedAt" to entity.updatedAtMillis.coerceAtLeast(0L),
                "deletedAtMillis" to entity.deletedAtMillis,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            return raw.filterValues { it != null } as Map<String, Any>
        }

        @Suppress("UNCHECKED_CAST")
        fun toUpdateMap(entity: HabitEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "title" to entity.title.trim().take(100).ifBlank { "Kebiasaan" },
                "description" to entity.description.trim().take(300),
                "category" to entity.category.trim().take(40).ifBlank { "Rutinitas" },
                "iconKey" to entity.iconKey.trim().take(40).ifBlank { "check" },
                "colorKey" to entity.colorKey.trim().take(30).ifBlank { "terracotta" },
                "timeOfDay" to TimeOfDay.fromName(entity.timeOfDay).name,
                "scheduleType" to ScheduleType.fromName(entity.scheduleType).name,
                "scheduledDaysMask" to entity.scheduledDaysMask.coerceIn(0, 127),
                "weeklyTargetCount" to entity.weeklyTargetCount.coerceIn(1, 7),
                "targetValue" to entity.targetValue.coerceIn(1, 10000),
                "unitLabel" to entity.unitLabel.trim().take(30),
                "archived" to entity.isArchived,
                "sortOrder" to entity.sortOrder.coerceIn(0, 100000),
                "clientUpdatedAt" to entity.updatedAtMillis.coerceAtLeast(0L),
                "deletedAtMillis" to entity.deletedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            return raw.filterValues { it != null } as Map<String, Any>
        }
    }
}

@Keep
@IgnoreExtraProperties
data class HabitLogDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val habitId: String = "",
    val dateKey: String = "",
    val progressValue: Long = 0L,
    val completed: Boolean = false,
    val note: String? = null,
    val clientUpdatedAt: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun toEntity(): HabitLogEntity = HabitLogEntity(
        id = id,
        habitId = habitId,
        dateKey = dateKey,
        progressValue = progressValue.toInt().coerceIn(0, 10000),
        isCompleted = completed,
        note = note.orEmpty(),
        updatedAtMillis = clientUpdatedAt,
        pendingSync = false,
        remoteKnown = true,
    )

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun toCreateMap(uid: String, entity: HabitLogEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "userId" to uid,
                "habitId" to entity.habitId,
                "dateKey" to entity.dateKey,
                "progressValue" to entity.progressValue.coerceIn(0, 10000),
                "completed" to entity.isCompleted,
                "note" to entity.note.trim().take(400).takeIf { it.isNotEmpty() },
                "clientUpdatedAt" to entity.updatedAtMillis.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            return raw.filterValues { it != null } as Map<String, Any>
        }

        fun toUpdateMap(entity: HabitLogEntity): Map<String, Any> = mapOf(
            "progressValue" to entity.progressValue.coerceIn(0, 10000),
            "completed" to entity.isCompleted,
            "note" to entity.note.trim().take(400),
            "clientUpdatedAt" to entity.updatedAtMillis.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
    }
}

@Keep
@IgnoreExtraProperties
data class DailyTodoDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateKey: String = "",
    val priority: String = TodoPriority.NORMAL.name,
    val completed: Boolean = false,
    val note: String? = null,
    val completedAtMillis: Long? = null,
    val deletedAtMillis: Long? = null,
    val clientUpdatedAt: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun toEntity(): DailyTodoEntity {
        val createdMs = createdAt?.toDate()?.time ?: clientUpdatedAt
        return DailyTodoEntity(
            id = id,
            title = title,
            dateKey = dateKey,
            priority = TodoPriority.fromName(priority).name,
            isCompleted = completed,
            note = note.orEmpty(),
            completedAtMillis = completedAtMillis,
            createdAtMillis = createdMs,
            updatedAtMillis = clientUpdatedAt,
            deletedAtMillis = deletedAtMillis,
            pendingSync = false,
            remoteKnown = true,
        )
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun toCreateMap(uid: String, entity: DailyTodoEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to entity.title.trim().take(160).ifBlank { "Tugas" },
                "dateKey" to entity.dateKey,
                "priority" to TodoPriority.fromName(entity.priority).name,
                "completed" to entity.isCompleted,
                "note" to entity.note.trim().take(400).takeIf { it.isNotEmpty() },
                "completedAtMillis" to entity.completedAtMillis,
                "deletedAtMillis" to entity.deletedAtMillis,
                "clientUpdatedAt" to entity.updatedAtMillis.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            return raw.filterValues { it != null } as Map<String, Any>
        }

        @Suppress("UNCHECKED_CAST")
        fun toUpdateMap(entity: DailyTodoEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "title" to entity.title.trim().take(160).ifBlank { "Tugas" },
                "dateKey" to entity.dateKey,
                "priority" to TodoPriority.fromName(entity.priority).name,
                "completed" to entity.isCompleted,
                "note" to entity.note.trim().take(400),
                "completedAtMillis" to entity.completedAtMillis,
                "deletedAtMillis" to entity.deletedAtMillis,
                "clientUpdatedAt" to entity.updatedAtMillis.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            return raw.filterValues { it != null } as Map<String, Any>
        }
    }
}

@Keep
@IgnoreExtraProperties
data class WeeklyReviewDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val weekKey: String = "",
    val reflectionNote: String = "",
    val moodRating: Long = 0L,
    val clientUpdatedAt: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun toEntity(): WeeklyReviewEntity = WeeklyReviewEntity(
        weekKey = weekKey.ifBlank { id },
        reflectionNote = reflectionNote,
        moodRating = moodRating.toInt().coerceIn(0, 5),
        updatedAtMillis = clientUpdatedAt,
        pendingSync = false,
        remoteKnown = true,
    )

    companion object {
        fun toCreateMap(uid: String, entity: WeeklyReviewEntity): Map<String, Any> = mapOf(
            "userId" to uid,
            "weekKey" to entity.weekKey,
            "reflectionNote" to entity.reflectionNote.trim().take(1000),
            "moodRating" to entity.moodRating.coerceIn(0, 5),
            "clientUpdatedAt" to entity.updatedAtMillis.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )

        fun toUpdateMap(entity: WeeklyReviewEntity): Map<String, Any> = mapOf(
            "reflectionNote" to entity.reflectionNote.trim().take(1000),
            "moodRating" to entity.moodRating.coerceIn(0, 5),
            "clientUpdatedAt" to entity.updatedAtMillis.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
    }
}
