package com.example.activitytracker.domain.repository

import com.example.activitytracker.domain.model.AppUsageSession
import com.example.activitytracker.domain.model.PendingUsageUpload
import com.example.activitytracker.domain.model.UsageCollectionResult
import kotlinx.coroutines.flow.Flow

interface UsageRepository {
    suspend fun collectAndStoreUsage(windowStartMillis: Long, windowEndMillis: Long): UsageCollectionResult
    fun observeRecentSessions(limit: Int): Flow<List<AppUsageSession>>
    suspend fun getPendingUpload(limit: Int): PendingUsageUpload
    suspend fun markUploaded(sessionIds: List<Long>, dailyIds: List<Long>)
}
