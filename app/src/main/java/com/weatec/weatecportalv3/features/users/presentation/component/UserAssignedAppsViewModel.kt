package com.weatec.weatecportalv3.features.users.presentation.component

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.api.GetAppsRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetUserAssignedAppsUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class UserAssignedAppsViewModel @Inject constructor(
    val getUserAssignedAppsUseCase: GetUserAssignedAppsUseCase,
    private val userId: Int,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _apps = mutableStateOf<List<App>>(emptyList())
    val apps: State<List<App>> = _apps

    var showLoader =  mutableStateOf(false)

    init {
        if (PermissionsManager.canViewModule(Module.UsersAssignedAppList.List)) {
            viewModelScope.launch {
                delay(100)
                getUserAssignedApps(currentPage)
            }
        }
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getUserAssignedApps(currentPage + 1)
        }
    }

    private fun getUserAssignedApps(page: Int) {
        showLoader.value = true

        viewModelScope.launch {
            try{
                getUserAssignedAppsUseCase.invoke(
                    GetAppsRequest(
                        appListSpecificUsers = true,
                        userId = userId.toString(),
                        page = page
                    )
                ).onSuccess { result ->
                    _apps.value += result.data ?: emptyList()
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    _uiEvent.emit(DefaultUiEvent.Success)
                    showLoader.value = false

                }.onFailure { error ->
                    _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
                }
            } finally {
                showLoader.value = false
            }
        }
    }
}

