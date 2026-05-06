package com.example.activitytracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.activitytracker.data.local.entity.AppUsageDailyEntity

@Dao
interface AppUsageDailyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AppUsageDailyEntity>)

    @Query("SELECT * FROM app_usage_daily WHERE synced = 0 ORDER BY dayStartTimestamp ASC LIMIT :limit")
    suspend fun getUnsynced(limit: Int): List<AppUsageDailyEntity>

    @Query("UPDATE app_usage_daily SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)
}
