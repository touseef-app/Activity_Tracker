package com.example.activitytracker.domain.usecase

import com.example.activitytracker.domain.repository.PermissionRepository

class CheckUsagePermissionUseCase(
    private val permissionRepository: PermissionRepository
) {
    operator fun invoke(): Boolean = permissionRepository.hasUsageStatsPermission()
}
