package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KalaDao {

    // --- Habits ---
    @Query("SELECT * FROM habits WHERE deletedAtMillis IS NULL ORDER BY sortOrder ASC, createdAtMillis ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getAllHabitsRaw(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: String): HabitEntity?

    @Query("SELECT * FROM habits WHERE pendingSync = 1")
    suspend fun getPendingSyncHabits(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabits(habits: List<HabitEntity>)

    // --- Habit Logs ---
    @Query("SELECT * FROM habit_logs")
    fun observeAllHabitLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllHabitLogsRaw(): List<HabitLogEntity>

    @Query("SELECT * FROM habit_logs WHERE id = :id LIMIT 1")
    suspend fun getHabitLogById(id: String): HabitLogEntity?

    @Query("SELECT * FROM habit_logs WHERE pendingSync = 1")
    suspend fun getPendingSyncHabitLogs(): List<HabitLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabitLog(log: HabitLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabitLogs(logs: List<HabitLogEntity>)

    // --- Daily Todos ---
    @Query("SELECT * FROM todos WHERE deletedAtMillis IS NULL ORDER BY isCompleted ASC, priority DESC, createdAtMillis ASC")
    fun observeAllTodos(): Flow<List<DailyTodoEntity>>

    @Query("SELECT * FROM todos")
    suspend fun getAllTodosRaw(): List<DailyTodoEntity>

    @Query("SELECT * FROM todos WHERE id = :id LIMIT 1")
    suspend fun getTodoById(id: String): DailyTodoEntity?

    @Query("SELECT * FROM todos WHERE pendingSync = 1")
    suspend fun getPendingSyncTodos(): List<DailyTodoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTodo(todo: DailyTodoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTodos(todos: List<DailyTodoEntity>)

    // --- Weekly Reviews ---
    @Query("SELECT * FROM weekly_reviews")
    fun observeAllWeeklyReviews(): Flow<List<WeeklyReviewEntity>>

    @Query("SELECT * FROM weekly_reviews")
    suspend fun getAllWeeklyReviewsRaw(): List<WeeklyReviewEntity>

    @Query("SELECT * FROM weekly_reviews WHERE weekKey = :weekKey LIMIT 1")
    suspend fun getWeeklyReview(weekKey: String): WeeklyReviewEntity?

    @Query("SELECT * FROM weekly_reviews WHERE pendingSync = 1")
    suspend fun getPendingSyncWeeklyReviews(): List<WeeklyReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyReview(review: WeeklyReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyReviews(reviews: List<WeeklyReviewEntity>)
}
