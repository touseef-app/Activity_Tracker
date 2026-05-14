package com.example.activitytracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.activitytracker.domain.usecase.CheckAccessibilityEnabledUseCase
import com.example.activitytracker.domain.usecase.GetRecentScreenTextEventsUseCase
import com.example.activitytracker.presentation.model.ScreenMonitorUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScreenMonitorViewModel(
    private val checkAccessibilityEnabledUseCase: CheckAccessibilityEnabledUseCase,
    private val getRecentScreenTextEventsUseCase: GetRecentScreenTextEventsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScreenMonitorUiState())
    val uiState: StateFlow<ScreenMonitorUiState> = _uiState.asStateFlow()

    init {
        refreshAccessibilityState()
        observeRecent()
    }

    fun refreshAccessibilityState() {
        _uiState.value = _uiState.value.copy(
            isAccessibilityEnabled = checkAccessibilityEnabledUseCase()
        )
    }

    private fun observeRecent() {
        viewModelScope.launch {
            val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            getRecentScreenTextEventsUseCase(50).collectLatest { events ->
                _uiState.value = _uiState.value.copy(
                    recentRows = events.map {
                        val at = formatter.format(Date(it.capturedAt))
                        val text = it.screenText.replace("\n", " ").take(140)
                        "${it.packageName} at $at: $text"
                    }
                )
            }
        }
    }
}

