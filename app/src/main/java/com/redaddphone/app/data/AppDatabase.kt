package com.redaddphone.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DailyStats::class, AppLimit::class, EcoLog::class, FocusSession::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dailyStatsDao(): DailyStatsDao
    abstract fun appLimitDao(): AppLimitDao
    abstract fun ecoLogDao(): EcoLogDao
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "redaddphone.db"
            ).build().also { instance = it }
        }
    }
}
