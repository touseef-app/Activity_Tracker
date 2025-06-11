package com.example.weatec.features.apps.presentation.apps_list_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.apps.data.AppInfo
import com.example.weatec.features.apps.data.api.GetAppsRequest
import com.example.weatec.features.apps.domain.usecase.GetAppsUseCase
import com.example.weatec.features.apps.data.AppsListFilters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppsListViewModel @Inject constructor(
    val getAppsUseCase: GetAppsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _apps = mutableStateOf<List<AppInfo>>(emptyList())
    val apps: State<List<AppInfo>> = _apps

    private var _selectedFilters = mutableStateOf(AppsListFilters())
    val selectedFilters = _selectedFilters

    init {
        getAppsList()
    }

    fun updateFilters(newFilters: AppsListFilters) {
        _selectedFilters.value = newFilters
        _apps.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = AppsListFilters()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages) {
            currentPage += 1
            getAppsList()
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getAppsList()
    }

    fun getAppsList() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppsUseCase.invoke(
                GetAppsRequest(
                    page = currentPage,
                )
            ).onSuccess { result ->
                _apps.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                currentPage -= 1
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}