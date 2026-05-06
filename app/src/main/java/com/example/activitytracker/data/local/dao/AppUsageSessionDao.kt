package com.example.activitytracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.activitytracker.data.local.entity.AppUsageSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppUsageSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AppUsageSessionEntity>)

    @Query("SELECT * FROM app_usage_sessions ORDER BY startTimestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<AppUsageSessionEntity>>

    @Query("SELECT * FROM app_usage_sessions WHERE synced = 0 ORDER BY startTimestamp ASC LIMIT :limit")
    suspend fun getUnsynced(limit: Int): List<AppUsageSessionEntity>

    @Query("UPDATE app_usage_sessions SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)
}
