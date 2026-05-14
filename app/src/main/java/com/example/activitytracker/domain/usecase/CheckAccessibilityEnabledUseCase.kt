package com.example.activitytracker.domain.usecase

import com.example.activitytracker.domain.repository.AccessibilityRepository

class CheckAccessibilityEnabledUseCase(
    private val accessibilityRepository: AccessibilityRepository
) {
    operator fun invoke(): Boolean = accessibilityRepository.isScreenTextServiceEnabled()
}

