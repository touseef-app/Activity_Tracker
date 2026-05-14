package com.example.activitytracker.presentation.model

data class ScreenMonitorUiState(
    val isAccessibilityEnabled: Boolean = false,
    val recentRows: List<String> = emptyList()
)

