package com.example.weatec.features.apps.presentation.app_groups_list

import android.R.attr.name
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppGroupFilters
import com.example.weatec.features.apps.data.AppsListFilters
import com.example.weatec.features.apps.data.api.GetAppGroupsRequest
import com.example.weatec.features.apps.data.api.GetAppsRequest
import com.example.weatec.features.apps.domain.usecase.GetAppGroupsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class AppGroupsListViewModel @Inject constructor(
    val getAppGroupsUseCase: GetAppGroupsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _groups = mutableStateOf<List<AppGroup>>(emptyList())
    val groups: State<List<AppGroup>> = _groups

    private var _selectedFilters = mutableStateOf(AppGroupFilters())
    val selectedFilters = _selectedFilters

    init {
        getGroupsList()
    }

    fun updateFilters(newFilters: AppGroupFilters) {
        _selectedFilters.value = newFilters
        _groups.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = AppGroupFilters()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages) {
            currentPage += 1
            getGroupsList()
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getGroupsList()
    }

    fun getGroupsList() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppGroupsUseCase.invoke(
                GetAppGroupsRequest(
                    groupName = _selectedFilters.value.groupName?.let { "like:$it" },
                    groupID = _selectedFilters.value.groupID,
                    page = currentPage,
                )
            ).onSuccess { result ->
                _groups.value += result.data ?: emptyList()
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