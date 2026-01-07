package com.weatec.weatecportalv3.features.apps.presentation.app_groups.app_groups_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.data.AppGroupFilters
import com.weatec.weatecportalv3.features.apps.data.api.GetAppGroupsRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.CreateAppGroupUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppGroupsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppGroupsListViewModel @Inject constructor(
    val getAppGroupsUseCase: GetAppGroupsUseCase,
    val createAppGroupUseCase: CreateAppGroupUseCase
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
        getGroupsList(currentPage)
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
        if (currentPage < totalPages && !showLoader.value) {
            getGroupsList(currentPage + 1)
        }
    }

    private fun resetList() {
        currentPage = 1
        totalPages = 1
        getGroupsList(currentPage)
    }

    fun getGroupsList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppGroupsUseCase.invoke(
                GetAppGroupsRequest(
                    groupName = _selectedFilters.value.groupName?.let { "like:$it" },
                    groupID = _selectedFilters.value.groupID,
                    page = page,
                )
            ).onSuccess { result ->
                _groups.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}