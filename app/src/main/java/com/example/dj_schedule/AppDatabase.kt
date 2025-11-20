package com.example.dj_schedule

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DJ::class, ScheduleSlot::class], // Добавляем ScheduleSlot
    version = 2, // Увеличиваем версию базы
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun djDao(): DJDao
    abstract fun scheduleDao(): ScheduleDao // Добавляем новый DAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dj_database"
                )
                    .fallbackToDestructiveMigration() // Добавляем для автоматической миграции при изменении версии
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}