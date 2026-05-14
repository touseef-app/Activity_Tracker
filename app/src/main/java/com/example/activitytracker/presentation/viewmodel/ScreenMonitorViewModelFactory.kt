package com.example.activitytracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.activitytracker.core.di.AppContainer

class ScreenMonitorViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScreenMonitorViewModel::class.java)) {
            return ScreenMonitorViewModel(
                checkAccessibilityEnabledUseCase = appContainer.checkAccessibilityEnabledUseCase,
                getRecentScreenTextEventsUseCase = appContainer.getRecentScreenTextEventsUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

