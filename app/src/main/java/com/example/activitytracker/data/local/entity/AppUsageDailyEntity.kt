package com.example.activitytracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_usage_daily",
    indices = [
        Index(value = ["packageName", "dayStartTimestamp"], unique = true),
        Index(value = ["synced"])
    ]
)
data class AppUsageDailyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val dayStartTimestamp: Long,
    val totalForegroundMillis: Long,
    val collectedAt: Long,
    val synced: Boolean = false
)
