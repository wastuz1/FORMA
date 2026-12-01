package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.DailyTodo
import com.example.domain.Habit
import com.example.domain.HabitLog
import com.example.domain.ScheduleType
import com.example.domain.TimeOfDay
import com.example.domain.TodoPriority
import com.example.domain.WeeklyReview

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val iconKey: String,
    val colorKey: String,
    val timeOfDay: String,
    val scheduleType: String,
    val scheduledDaysMask: Int,
    val weeklyTargetCount: Int,
    val targetValue: Int,
    val unitLabel: String,
    val isArchived: Boolean,
    val sortOrder: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val deletedAtMillis: Long? = null,
    val pendingSync: Boolean = true,
    val remoteKnown: Boolean = false,
) {
    fun toDomain(): Habit = Habit(
        id = id,
        title = title,
        description = description,
        category = category,
        iconKey = iconKey,
        colorKey = colorKey,
        timeOfDay = TimeOfDay.fromName(timeOfDay),
        scheduleType = ScheduleType.fromName(scheduleType),
        scheduledDaysMask = scheduledDaysMask,
        weeklyTargetCount = weeklyTargetCount,
        targetValue = targetValue,
        unitLabel = unitLabel,
        isArchived = isArchived,
        sortOrder = sortOrder,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
    )

    companion object {
        fun fromDomain(
            habit: Habit,
            deletedAtMillis: Long? = null,
            pendingSync: Boolean = true,
            remoteKnown: Boolean = false,
        ): HabitEntity = HabitEntity(
            id = habit.id,
            title = habit.title,
            description = habit.description,
            category = habit.category,
            iconKey = habit.iconKey,
            colorKey = habit.colorKey,
            timeOfDay = habit.timeOfDay.name,
            scheduleType = habit.scheduleType.name,
            scheduledDaysMask = habit.scheduledDaysMask,
            weeklyTargetCount = habit.weeklyTargetCount,
            targetValue = habit.targetValue,
            unitLabel = habit.unitLabel,
            isArchived = habit.isArchived,
            sortOrder = habit.sortOrder,
            createdAtMillis = habit.createdAtMillis,
            updatedAtMillis = habit.updatedAtMillis,
            deletedAtMillis = deletedAtMillis,
            pendingSync = pendingSync,
            remoteKnown = remoteKnown,
        )
    }
}

@Entity(tableName = "habit_logs")
data class HabitLogEntity(
    @PrimaryKey val id: String, // "${habitId}_${dateKey}"
    val habitId: String,
    val dateKey: String,
    val progressValue: Int,
    val isCompleted: Boolean,
    val note: String,
    val updatedAtMillis: Long,
    val pendingSync: Boolean = true,
    val remoteKnown: Boolean = false,
) {
    fun toDomain(): HabitLog = HabitLog(
        id = id,
        habitId = habitId,
        dateKey = dateKey,
        progressValue = progressValue,
        isCompleted = isCompleted,
        note = note,
        updatedAtMillis = updatedAtMillis,
    )
}

@Entity(tableName = "todos")
data class DailyTodoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val dateKey: String,
    val priority: String,
    val isCompleted: Boolean,
    val note: String,
    val completedAtMillis: Long?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val deletedAtMillis: Long? = null,
    val pendingSync: Boolean = true,
    val remoteKnown: Boolean = false,
) {
    fun toDomain(): DailyTodo = DailyTodo(
        id = id,
        title = title,
        dateKey = dateKey,
        priority = TodoPriority.fromName(priority),
        isCompleted = isCompleted,
        note = note,
        completedAtMillis = completedAtMillis,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
    )
}

@Entity(tableName = "weekly_reviews")
data class WeeklyReviewEntity(
    @PrimaryKey val weekKey: String,
    val reflectionNote: String,
    val moodRating: Int,
    val updatedAtMillis: Long,
    val pendingSync: Boolean = true,
    val remoteKnown: Boolean = false,
) {
    fun toDomain(): WeeklyReview = WeeklyReview(
        weekKey = weekKey,
        reflectionNote = reflectionNote,
        moodRating = moodRating,
        updatedAtMillis = updatedAtMillis,
    )
}
