package com.example.activitytracker.presentation.model

data class UsageUiState(
    val hasUsagePermission: Boolean = false,
    val isCollecting: Boolean = false,
    val lastCollectionMessage: String = "",
    val recentUsageRows: List<String> = emptyList()
)
