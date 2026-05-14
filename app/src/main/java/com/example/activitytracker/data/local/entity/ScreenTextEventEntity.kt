package com.example.activitytracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "screen_text_events",
    indices = [
        Index(value = ["capturedAt"]),
        Index(value = ["synced"]),
        Index(value = ["packageName"])
    ]
)
data class ScreenTextEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packageName: String,
    val className: String?,
    val eventType: Int,
    val capturedAt: Long,
    val windowTitle: String?,
    val screenText: String,
    val synced: Boolean = false
)
