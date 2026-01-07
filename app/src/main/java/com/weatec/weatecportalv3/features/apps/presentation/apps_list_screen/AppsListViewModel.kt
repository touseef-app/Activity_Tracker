package com.weatec.weatecportalv3.features.apps.presentation.apps_list_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.api.GetAppsRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppsUseCase
import com.weatec.weatecportalv3.features.apps.data.AppsListFilters
import com.weatec.weatecportalv3.features.apps.domain.usecase.DeleteUserAssignedAppUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetUserAssignedAppsUseCase
import com.weatec.weatecportalv3.features.apps.navigation.FilteredAppsList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppsListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    val getAppsUseCase: GetAppsUseCase,
    private val deleteUserAssignedAppUseCase: DeleteUserAssignedAppUseCase,
    val getUserAssignedAppsUseCase: GetUserAssignedAppsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1
    var totalRecords: Int? = null

    private var _apps = mutableStateOf<List<App>>(emptyList())
    val apps: State<List<App>> = _apps

    private var _selectedFilters = mutableStateOf(AppsListFilters())
    val selectedFilters = _selectedFilters

    private var _isShowingUserAppList = false
    val isShowingUserAppList: Boolean
        get() = _isShowingUserAppList

    private var _isShowingNewAppList = false
    val isShowingNewAppList: Boolean
        get() = _isShowingNewAppList

    init {
        if (savedStateHandle.toRoute<FilteredAppsList>().userAppList != null) {
            _isShowingUserAppList = true
        }
        if (savedStateHandle.toRoute<FilteredAppsList>().newAppList != null) {
            _isShowingNewAppList = true
        }
        getAppsList(currentPage)
    }

    fun appDeleted(appId: Int) {
        _apps.value = _apps.value.filterNot { it.id == appId }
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
        if (currentPage < totalPages && !showLoader.value) {
            getAppsList(currentPage + 1)
        }
    }

    private fun resetList() {
        currentPage = 1
        totalPages = 1
        getAppsList(currentPage)
    }

    fun getAppsList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            var categorizationList:MutableList<String> = mutableListOf()
            if (_selectedFilters.value.otherDeviceCategory.categoryName != null) {
                categorizationList.add("JSONLIKE:1:category_name_tx:" + _selectedFilters.value.otherDeviceCategory.categoryName)
            }
            if (_selectedFilters.value.otherDeviceCategory.categoryLevel != null) {
                categorizationList.add("JSONLIKE:1:category_level_cd:" + _selectedFilters.value.otherDeviceCategory.categoryLevel)
            }
            if (_selectedFilters.value.phoneCategory.categoryName != null) {
                categorizationList.add("JSONLIKE:2:category_name_tx:" + _selectedFilters.value.phoneCategory.categoryName)
            }
            if (_selectedFilters.value.phoneCategory.categoryLevel != null) {
                categorizationList.add("JSONLIKE:2:category_level_cd:" + _selectedFilters.value.phoneCategory.categoryLevel)
            }
            val req = GetAppsRequest(
                categorization = if (categorizationList.isNotEmpty()) categorizationList.joinToString(
                    "||"
                ) else null,
                id = _selectedFilters.value.appID?.toIntOrNull(),
                userName = if (_selectedFilters.value.userName != null) "like:" + _selectedFilters.value.userName else null,
                appPlatform = if (_selectedFilters.value.platform != null) "like:" + _selectedFilters.value.platform?.value else null,
                appName = if (_selectedFilters.value.appName != null) "like:" + _selectedFilters.value.appName else null,
                appPackageName = if (_selectedFilters.value.packageName != null) "like:" + _selectedFilters.value.packageName else null,
                page = page,
            )
            if (_isShowingUserAppList) {
                getUserAssignedApps(req)
            } else if (isShowingNewAppList) {
                getApps(req.copy(
                    categorization = "JSONLIKE:1:category_name_tx:NewApp",
                    order = null
                ))
            } else {
                getApps(req)
            }
        }
    }

    private fun getApps(request: GetAppsRequest) {
        viewModelScope.launch {
            getAppsUseCase.invoke(
                request
            ).onSuccess { result ->
                _apps.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                totalRecords = result.totalRecords
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    private fun getUserAssignedApps(request: GetAppsRequest) {
        viewModelScope.launch {
            getUserAssignedAppsUseCase.invoke(
                request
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

    fun deleteUserAssignedApp(appId: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteUserAssignedAppUseCase.invoke(appId).onSuccess {
                appDeleted(appId)
                _uiEvent.emit(DefaultUiEvent.RecordDeleted("App deleted successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

}