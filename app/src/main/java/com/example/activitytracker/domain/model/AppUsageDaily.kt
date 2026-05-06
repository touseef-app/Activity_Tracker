package com.example.activitytracker.domain.model

data class AppUsageDaily(
    val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val dayStartTimestamp: Long,
    val totalForegroundMillis: Long,
    val collectedAt: Long,
    val synced: Boolean
)
