package com.example.weatec.features.apps.presentation.app_usage_length.app_usage_length_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.apps.data.AppUsage
import com.example.weatec.features.apps.data.AppUsageLengthFilters
import com.example.weatec.features.apps.data.api.GetAppUsageLengthRequest
import com.example.weatec.features.apps.domain.usecase.GetAppUsageLengthUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppUsageLengthViewModel @Inject constructor(
    val getAppUsageLengthUseCase: GetAppUsageLengthUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _apps = mutableStateOf<List<AppUsage>>(emptyList())
    val apps: State<List<AppUsage>> = _apps

    private var _selectedFilters = mutableStateOf(AppUsageLengthFilters())
    val selectedFilters = _selectedFilters

    init {
        getAppUsageList(currentPage)
    }

    fun updateFilters(newFilters: AppUsageLengthFilters) {
        _selectedFilters.value = newFilters
        _apps.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = AppUsageLengthFilters()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages) {
            getAppUsageList(currentPage + 1)
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getAppUsageList(currentPage)
    }

    fun getAppUsageList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            val req = GetAppUsageLengthRequest(
                name = _selectedFilters.value.name,
                id = _selectedFilters.value.id,
                packageName = _selectedFilters.value.packageName,
                timeSpent = if (_selectedFilters.value.timeSpent != null) ">=::" + _selectedFilters.value.timeSpent else null,
                eventDate = _selectedFilters.value.eventDate,
                page = page,
            )
            getAppUsageLengthUseCase.invoke(
                req
            ).onSuccess { result ->
                _apps.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}