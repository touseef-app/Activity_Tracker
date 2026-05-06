package com.example.activitytracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.activitytracker.core.di.AppContainer

class UsageViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsageViewModel::class.java)) {
            return UsageViewModel(
                checkUsagePermissionUseCase = appContainer.checkUsagePermissionUseCase,
                collectUsageNowUseCase = appContainer.collectUsageNowUseCase,
                getRecentUsageUseCase = appContainer.getRecentUsageUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
