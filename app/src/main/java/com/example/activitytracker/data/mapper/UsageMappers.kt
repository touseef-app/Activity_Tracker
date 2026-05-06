package com.example.activitytracker.data.mapper

import com.example.activitytracker.data.local.entity.AppUsageDailyEntity
import com.example.activitytracker.data.local.entity.AppUsageSessionEntity
import com.example.activitytracker.domain.model.AppUsageDaily
import com.example.activitytracker.domain.model.AppUsageSession

fun AppUsageSessionEntity.toDomain(): AppUsageSession = AppUsageSession(
    id = id,
    packageName = packageName,
    appName = appName,
    startTimestamp = startTimestamp,
    endTimestamp = endTimestamp,
    durationMillis = durationMillis,
    collectedAt = collectedAt,
    synced = synced
)

fun AppUsageDailyEntity.toDomain(): AppUsageDaily = AppUsageDaily(
    id = id,
    packageName = packageName,
    appName = appName,
    dayStartTimestamp = dayStartTimestamp,
    totalForegroundMillis = totalForegroundMillis,
    collectedAt = collectedAt,
    synced = synced
)
