package com.example.activitytracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.activitytracker.domain.usecase.CheckUsagePermissionUseCase
import com.example.activitytracker.domain.usecase.CollectUsageNowUseCase
import com.example.activitytracker.domain.usecase.GetRecentUsageUseCase
import com.example.activitytracker.presentation.model.UsageUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UsageViewModel(
    private val checkUsagePermissionUseCase: CheckUsagePermissionUseCase,
    private val collectUsageNowUseCase: CollectUsageNowUseCase,
    private val getRecentUsageUseCase: GetRecentUsageUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(UsageUiState())
    val uiState: StateFlow<UsageUiState> = _uiState.asStateFlow()

    init {
        refreshPermissionState()
        observeRecentUsage()
    }

    fun refreshPermissionState() {
        _uiState.value = _uiState.value.copy(
            hasUsagePermission = checkUsagePermissionUseCase()
        )
    }

    fun collectNow() {
        if (!_uiState.value.hasUsagePermission) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCollecting = true)
            val now = System.currentTimeMillis()
            val oneDayAgo = now - ONE_DAY_MILLIS
            val result = collectUsageNowUseCase(
                windowStartMillis = oneDayAgo,
                windowEndMillis = now
            )
            _uiState.value = _uiState.value.copy(
                isCollecting = false,
                lastCollectionMessage = "Collected ${result.sessionsInserted} sessions, ${result.dailyInserted} daily rows"
            )
        }
    }

    private fun observeRecentUsage() {
        viewModelScope.launch {
            getRecentUsageUseCase(10).collectLatest { sessions ->
                val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                _uiState.value = _uiState.value.copy(
                    recentUsageRows = sessions.map {
                        val at = formatter.format(Date(it.startTimestamp))
                        "${it.appName} (${it.packageName}) at $at for ${it.durationMillis / 1000}s"
                    }
                )
            }
        }
    }

    private companion object {
        const val ONE_DAY_MILLIS = 24L * 60L * 60L * 1000L
    }
}
