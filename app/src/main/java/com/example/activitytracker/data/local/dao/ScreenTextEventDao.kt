package com.example.activitytracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.activitytracker.data.local.entity.ScreenTextEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenTextEventDao {
    @Insert
    suspend fun insert(item: ScreenTextEventEntity): Long

    @Query("SELECT * FROM screen_text_events ORDER BY capturedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ScreenTextEventEntity>>

    @Query("SELECT * FROM screen_text_events WHERE synced = 0 ORDER BY capturedAt ASC LIMIT :limit")
    suspend fun getUnsynced(limit: Int): List<ScreenTextEventEntity>

    @Query("UPDATE screen_text_events SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)
}
