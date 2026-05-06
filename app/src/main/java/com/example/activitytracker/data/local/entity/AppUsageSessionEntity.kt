package com.example.activitytracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_usage_sessions",
    indices = [
        Index(value = ["packageName", "startTimestamp"], unique = true),
        Index(value = ["synced"])
    ]
)
data class AppUsageSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val durationMillis: Long,
    val collectedAt: Long,
    val synced: Boolean = false
)
