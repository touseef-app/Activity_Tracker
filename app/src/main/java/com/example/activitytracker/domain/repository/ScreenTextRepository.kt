package com.example.activitytracker.domain.repository

import com.example.activitytracker.domain.model.PendingScreenTextUpload
import com.example.activitytracker.domain.model.ScreenTextEvent
import kotlinx.coroutines.flow.Flow

interface ScreenTextRepository {
    suspend fun insertEvent(event: ScreenTextEvent)
    fun observeRecent(limit: Int): Flow<List<ScreenTextEvent>>
    suspend fun getPendingUpload(limit: Int): PendingScreenTextUpload
    suspend fun markUploaded(ids: List<Long>)
}
