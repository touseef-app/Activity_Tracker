package com.example.activitytracker.domain.repository

interface PermissionRepository {
    fun hasUsageStatsPermission(): Boolean
}
