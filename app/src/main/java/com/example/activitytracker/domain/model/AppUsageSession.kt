package com.example.activitytracker.domain.model

data class AppUsageSession(
    val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val durationMillis: Long,
    val collectedAt: Long,
    val synced: Boolean
)
