package com.example.activitytracker.domain.model

data class ScreenTextEvent(
    val id: Long = 0L,
    val packageName: String,
    val className: String?,
    val eventType: Int,
    val capturedAt: Long,
    val windowTitle: String?,
    val screenText: String,
    val synced: Boolean
)
