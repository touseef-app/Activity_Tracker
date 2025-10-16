package com.weatec.weatecportalv3.features.apps.presentation.select_app_dialog

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppsInGroupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class SelectAppViewModel @Inject constructor(
    private val getAppsInGroupUseCase: GetAppsInGroupUseCase,
) : ViewModel() {
    val showLoader = mutableStateOf(true)
    val appName = mutableStateOf("")

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _appsList = mutableStateOf<List<App>>(emptyList())
    val appsList : State<List<App>> = _appsList

    private var _selectedApps = mutableStateOf<List<App>>(emptyList())
    val selectedApps : State<List<App>> = _selectedApps

    fun onAppSelected(app: App) {
        _appsList.value -= app
        _selectedApps.value += app
    }

    init {
        getAppsInGroup(currentPage)
    }

    fun resetList() {
        _appsList.value = emptyList()
        currentPage = 1
        totalPages = 1
        getAppsInGroup(currentPage)
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getAppsInGroup(currentPage + 1)
        }
    }

    private fun getAppsInGroup(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppsInGroupUseCase.invoke(groupId = "IS_NULL", order = "desc", page = page,
                appName = if (appName.value == "") null else "like:${appName.value}"
            ).onSuccess { result ->
                _appsList.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}