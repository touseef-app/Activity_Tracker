package com.weatec.weatecportalv3.features.apps.presentation.check_apps

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.api.GetAppTrackViewUrlRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppsRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppTrackViewUrlUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppsUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDevicePlatformsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class CheckAppsViewModel @Inject constructor(
    private val getDevicePlatformsUseCase: GetDevicePlatformsUseCase,
    private val getAppsUseCase: GetAppsUseCase,
    private val getAppTrackViewUrlUseCase: GetAppTrackViewUrlUseCase,
) : ViewModel() {

    val validateForm = mutableStateOf(false)
    val showLoader = mutableStateOf(false)
    val keyWord = mutableStateOf("")
    val platform = mutableStateOf<DropdownItem?>(null)
    var appsCurrentPage: Int = 1
    var appsTotalPages: Int = 1

    private var _checkAppsState = MutableStateFlow(CheckAppsState())
    val checkAppsState = _checkAppsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getPlatforms()
    }

    fun loadNextPage() {
        if (appsCurrentPage < appsTotalPages && !showLoader.value) {
            getAppsList(page = appsCurrentPage + 1)
        }
    }

    private fun getPlatforms() {
        viewModelScope.launch {
            setPlatformsState(DataState.Loading, emptyList())
            getDevicePlatformsUseCase.invoke()
                .onSuccess { result ->
                    val arr = listOf(DropdownItem(label = "All", value = "All")) + result
                    setPlatformsState(DataState.Success, arr)
                }.onFailure { error ->
                    setPlatformsState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setPlatformsState(state: DataState, data: List<DropdownItem>) {
        dataStateMutex.withLock {
            _checkAppsState.update {
                it.copy(platformsState = state, platforms = data)
            }
        }
    }

    fun validateForm() {
        validateForm.value = true
        if (platform.value != null && keyWord.value.isNotEmpty()) {
            _checkAppsState.update {
                it.copy(appsList = emptyList())
            }
            getAppsList(1)
        }
    }

    suspend fun getTrackViewUrl(appId: Int, packageName: String, platform: String): String? {
        return getAppTrackViewUrlUseCase.invoke(
            appId,
            GetAppTrackViewUrlRequest(appPackageName = packageName, platform)
        ).getOrNull()
    }

    private fun getAppsList(page: Int) {
        viewModelScope.launch {
            setAppsListState(DataState.Loading, emptyList())
            getAppsUseCase.invoke(
                GetAppsRequest(
                    appPlatform = if (platform.value?.value == "All") null else "like:${platform.value?.value}",
                    appHash = "like:${keyWord.value}",
                    page = page
                )
            )
                .onSuccess { result ->
                    appsCurrentPage = result.currentPage
                    appsTotalPages = result.totalPages
                    setAppsListState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setAppsListState(DataState.Error(error.message ?: "No app found"), emptyList())
                }
        }
    }

    private suspend fun setAppsListState(state: DataState, data: List<App>) {
        dataStateMutex.withLock {
            _checkAppsState.update {
                it.copy(appsListState = state, appsList = it.appsList + data)
            }
        }
    }

}

data class CheckAppsState(

    val platformsState: DataState = DataState.Idle,
    val platforms: List<DropdownItem> = emptyList(),

    val appsListState: DataState = DataState.Idle,
    val appsList: List<App> = emptyList(),

    )
