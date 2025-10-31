package com.weatec.weatecportalv3.features.installer_source.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.weatec.weatecportalv3.features.apps.data.api.GetInstallerSourcesRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetInstallerSourcesUseCase
import com.weatec.weatecportalv3.features.installer_source.domain.use_case.UpdateInstallerSourceUseCase
import com.weatec.weatecportalv3.core.utils.AppConstants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject


@HiltViewModel
class InstallerSourceViewModel @Inject constructor(
    private val getInstallerSourcesUseCase: GetInstallerSourcesUseCase,
    private val updateInstallerSourceUseCase: UpdateInstallerSourceUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(false)
    val searchText = mutableStateOf("")
    var currentPage: Int = 1
    var totalPages: Int = 1
    private var getInstallerSourceJob: Job? = null

    private val dataStateMutex = Mutex()
    private var _dataState = MutableStateFlow(InstallerSourceState())
    val dataState = _dataState.asStateFlow()

    init {
        getInstallerSourcesList(currentPage)
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getInstallerSourcesList(page = currentPage + 1)
        }
    }

    fun onSearchTextChanged(text: String) {
        searchText.value = text
        getInstallerSourceJob?.cancel()
        getInstallerSourceJob = viewModelScope.launch {
            delay(1000L)
            _dataState.value = _dataState.value.copy(installerSourcesList = emptyList())
            getInstallerSourcesList(1)
        }
    }

    private fun getInstallerSourcesList(page: Int) {
        viewModelScope.launch {
            setInstallerSourcesState(DataState.Loading, emptyList())
            getInstallerSourcesUseCase.invoke(
                GetInstallerSourcesRequest(
                    page = page,
                    perPage = AppConstants.PER_PAGE,
                    select = "installer_source_id,installer_package_name,record_creat_dt,create_incident",
                    globalSearch = if (searchText.value != "") searchText.value else null
                )
            ).onSuccess { result ->
                currentPage = result.currentPage
                totalPages = result.totalPages
                setInstallerSourcesState(DataState.Success, result.data ?: emptyList())
            }.onFailure { error ->
                setInstallerSourcesState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setInstallerSourcesState(state: DataState, data: List<InstallerSource>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(installerSourcesListState = state, installerSourcesList = it.installerSourcesList + data)
            }
        }
    }

    fun updateInstallerSource(request: InstallerSource) {
        viewModelScope.launch {
            setUpdateInstallerSourcesState(DataState.Loading)
            updateInstallerSourceUseCase.invoke(request)
                .onSuccess { result ->
                    updateInstallerSourceItem(request)
                    setUpdateInstallerSourcesState(DataState.SuccessWithMessage(result))
                }.onFailure { error ->
                    setUpdateInstallerSourcesState(DataState.Error(error.message ?: ""))
            }
        }
    }

    private suspend fun setUpdateInstallerSourcesState(state: DataState) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(updateInstallerSourcesState = state)
            }
        }
    }

    private suspend fun updateInstallerSourceItem(updatedItem: InstallerSource) {
        dataStateMutex.withLock {
            val currentState = _dataState.value

            val updatedList = currentState.installerSourcesList.map {
                if (it.id == updatedItem.id) updatedItem else it
            }

            _dataState.value = currentState.copy(installerSourcesList = updatedList)
        }
    }

}



data class InstallerSourceState(

    val updateInstallerSourcesState: DataState = DataState.Idle,

    val installerSourcesListState: DataState = DataState.Idle,
    val installerSourcesList: List<InstallerSource> = emptyList(),

    )