package com.example.activitytracker.data.source.model

data class RawUsageDaily(
    val packageName: String,
    val appName: String,
    val dayStartTimestamp: Long,
    val totalForegroundMillis: Long
)
