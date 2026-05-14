package com.example.activitytracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.activitytracker.data.local.dao.AppUsageDailyDao
import com.example.activitytracker.data.local.dao.AppUsageSessionDao
import com.example.activitytracker.data.local.dao.ScreenTextEventDao
import com.example.activitytracker.data.local.entity.AppUsageDailyEntity
import com.example.activitytracker.data.local.entity.AppUsageSessionEntity
import com.example.activitytracker.data.local.entity.ScreenTextEventEntity

@Database(
    entities = [AppUsageSessionEntity::class, AppUsageDailyEntity::class, ScreenTextEventEntity::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appUsageSessionDao(): AppUsageSessionDao
    abstract fun appUsageDailyDao(): AppUsageDailyDao
    abstract fun screenTextEventDao(): ScreenTextEventDao

    companion object {
        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "activity_tracker.db"
            ).fallbackToDestructiveMigration().build()
        }
    }
}
