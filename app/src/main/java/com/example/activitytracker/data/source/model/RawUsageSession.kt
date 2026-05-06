package com.example.activitytracker.data.source.model

data class RawUsageSession(
    val packageName: String,
    val appName: String,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val durationMillis: Long
)
