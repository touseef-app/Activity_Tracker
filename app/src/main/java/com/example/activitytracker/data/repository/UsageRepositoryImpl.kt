package com.example.activitytracker.data.repository

import android.content.Context
import com.example.activitytracker.data.local.dao.AppUsageDailyDao
import com.example.activitytracker.data.local.dao.AppUsageSessionDao
import com.example.activitytracker.data.local.entity.AppUsageDailyEntity
import com.example.activitytracker.data.local.entity.AppUsageSessionEntity
import com.example.activitytracker.data.mapper.toDomain
import com.example.activitytracker.data.source.UsageStatsCollector
import com.example.activitytracker.domain.model.AppUsageSession
import com.example.activitytracker.domain.model.PendingUsageUpload
import com.example.activitytracker.domain.model.UsageCollectionResult
import com.example.activitytracker.domain.repository.UsageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UsageRepositoryImpl(
    private val appContext: Context,
    private val sessionDao: AppUsageSessionDao,
    private val dailyDao: AppUsageDailyDao,
    private val usageStatsCollector: UsageStatsCollector
) : UsageRepository {
    override suspend fun collectAndStoreUsage(
        windowStartMillis: Long,
        windowEndMillis: Long
    ): UsageCollectionResult {
        val collectedAt = System.currentTimeMillis()
        val sessions = usageStatsCollector.collectSessions(windowStartMillis, windowEndMillis)
            .filterNot { it.packageName == appContext.packageName }
            .map {
                AppUsageSessionEntity(
                    packageName = it.packageName,
                    appName = it.appName,
                    startTimestamp = it.startTimestamp,
                    endTimestamp = it.endTimestamp,
                    durationMillis = it.durationMillis,
                    collectedAt = collectedAt,
                    synced = false
                )
            }

        val daily = usageStatsCollector.collectDaily(windowStartMillis, windowEndMillis)
            .filterNot { it.packageName == appContext.packageName }
            .map {
                AppUsageDailyEntity(
                    packageName = it.packageName,
                    appName = it.appName,
                    dayStartTimestamp = it.dayStartTimestamp,
                    totalForegroundMillis = it.totalForegroundMillis,
                    collectedAt = collectedAt,
                    synced = false
                )
            }

        if (sessions.isNotEmpty()) sessionDao.upsertAll(sessions)
        if (daily.isNotEmpty()) dailyDao.upsertAll(daily)

        return UsageCollectionResult(
            sessionsInserted = sessions.size,
            dailyInserted = daily.size
        )
    }

    override fun observeRecentSessions(limit: Int): Flow<List<AppUsageSession>> {
        return sessionDao.observeRecent(limit).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getPendingUpload(limit: Int): PendingUsageUpload {
        val sessions = sessionDao.getUnsynced(limit).map { it.toDomain() }
        val daily = dailyDao.getUnsynced(limit).map { it.toDomain() }
        return PendingUsageUpload(
            sessions = sessions,
            dailyAggregates = daily
        )
    }

    override suspend fun markUploaded(sessionIds: List<Long>, dailyIds: List<Long>) {
        if (sessionIds.isNotEmpty()) sessionDao.markSynced(sessionIds)
        if (dailyIds.isNotEmpty()) dailyDao.markSynced(dailyIds)
    }
}
