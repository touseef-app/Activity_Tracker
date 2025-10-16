package com.weatec.weatecportalv3.features.scoring_dashboard.presentation.scoring_dashboard

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceSourcesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject


@HiltViewModel
class ScoringDashboardViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
    private val getDeviceSourcesUseCase: GetDeviceSourcesUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(false)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(ScoringDashboardState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()

    var startDate = mutableStateOf("")
    var endDate = mutableStateOf("")
    var selectedSource = mutableStateOf<DropdownItem?>(DropdownItem("All", value = "All"))

    init {
        getDeviceSources()
    }

    fun getDeviceSources() {
        viewModelScope.launch {
            setSourcesState(DataState.Loading, emptyList())
            getDeviceSourcesUseCase.invoke().onSuccess {
                setSourcesState(DataState.Success, listOf(DropdownItem("All", value = "All")) + it)
            }.onFailure {
                setSourcesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setSourcesState(state: DataState, data: List<DropdownItem>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(sourcesState = state, sourcesList = data)
            }
        }
    }

}

data class ScoringDashboardState(

    val sourcesState: DataState = DataState.Loading,
    val sourcesList: List<DropdownItem> = emptyList(),

    )