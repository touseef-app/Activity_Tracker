package com.weatec.weatecportalv3.features.apps.presentation.apps_filter_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.apps.data.AppDeviceCategory
import com.weatec.weatecportalv3.features.apps.data.AppsListFilters
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.apps.navigation.FilteredAppsFilter
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDevicePlatformsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class AppsFilterViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDevicePlatformsUseCase: GetDevicePlatformsUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(AppsFilterState())
    val filtersState = _filtersState.asStateFlow()

    var appName = mutableStateOf<String?>(null)
    var appID = mutableStateOf<String?>(null)
    var packageName = mutableStateOf<String?>(null)
    var userName = mutableStateOf<String?>(null)
    var platform = mutableStateOf<DropdownItem?>(null)
    var otherDeviceCategoryName = mutableStateOf<String?>(null)
    var otherDeviceScoreLevel = mutableStateOf<String?>(null)
    var phoneCategoryName = mutableStateOf<String?>(null)
    var phoneScoreLevel = mutableStateOf<String?>(null)


    private var _isShowingUserAppList = false
    val isShowingUserAppList: Boolean
        get() = _isShowingUserAppList

    private var _isShowingNewAppList = false
    val isShowingNewAppList: Boolean
        get() = _isShowingNewAppList

    init {
        if (savedStateHandle.toRoute<FilteredAppsFilter>().userAppList != null) {
            _isShowingUserAppList = true
        }
        if (savedStateHandle.toRoute<FilteredAppsFilter>().newAppList != null) {
            _isShowingNewAppList = true
        }
        getPlatformsList()
    }

    fun populateFilters(filters: AppsListFilters) {
        appName.value = filters.appName
        appID.value = filters.appID
        packageName.value = filters.packageName
        platform.value = filters.platform
        otherDeviceCategoryName.value = filters.otherDeviceCategory.categoryName
        otherDeviceScoreLevel.value = filters.otherDeviceCategory.categoryLevel
        phoneCategoryName.value = filters.phoneCategory.categoryName
        phoneScoreLevel.value = filters.phoneCategory.categoryLevel
        userName.value = filters.userName
    }

    fun onSave(): AppsListFilters? {
        return AppsListFilters(
            appName.value,
            appID.value,
            packageName.value,
            userName.value,
            platform.value,
            AppDeviceCategory(
                categoryName = otherDeviceCategoryName.value,
                categoryLevel = otherDeviceScoreLevel.value,
            ),
            AppDeviceCategory(
                categoryName = phoneCategoryName.value,
                categoryLevel = phoneScoreLevel.value,
            )
        )
    }

    private fun getPlatformsList() {
        viewModelScope.launch {
            getDevicePlatformsUseCase.invoke().onSuccess {
                val arr = listOf(DropdownItem(label = "All", value = "All")) + it
                setPlatformsState(DataState.Success, arr)
            }.onFailure {
                setPlatformsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun setPlatformsState(state: DataState, data: List<DropdownItem>) {
        _filtersState.update {
            it.copy(platformsState = state, platformsList = data)
        }
    }

}

data class AppsFilterState(

    val platformsState: DataState = DataState.Loading,
    val platformsList: List<DropdownItem> = emptyList(),
)