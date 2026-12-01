package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        HabitEntity::class,
        HabitLogEntity::class,
        DailyTodoEntity::class,
        WeeklyReviewEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class KalaDatabase : RoomDatabase() {
    abstract fun kalaDao(): KalaDao

    companion object {
        @Volatile
        private var INSTANCE: KalaDatabase? = null

        fun getInstance(context: Context): KalaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KalaDatabase::class.java,
                    "kala_habits.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
