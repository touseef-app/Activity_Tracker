package com.weatec.weatecportalv3.features.device_high_scoring.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.device_high_scoring.data.DeviceHighScoring
import com.weatec.weatecportalv3.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.weatec.weatecportalv3.features.device_high_scoring.domain.use_case.GetDevicesHighScoringUseCase
import com.weatec.weatecportalv3.features.device_high_scoring.navigation.DevicesHighScoring
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class DeviceHighScoringListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDevicesHighScoringUseCase: GetDevicesHighScoringUseCase,
//    private val updateInstallerSourceUseCase: UpdateInstallerSourceUseCase,
) : ViewModel() {
    private val devicesHighScoringReport: DevicesHighScoring = savedStateHandle.toRoute<DevicesHighScoring>()

    val showLoader = mutableStateOf(true)
//    val selectedDate = mutableStateOf("")

    var currentPage: Int = 1
    var totalPages: Int = 1


    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _devicesHighScoringList = mutableStateOf<List<DeviceHighScoring>>(emptyList())
    val devicesHighScoringList: State<List<DeviceHighScoring>> = _devicesHighScoringList

    init {
        getDevices(currentPage)
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getDevices(page = currentPage + 1)
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        _devicesHighScoringList.value = emptyList()
        getDevices(currentPage)
    }

    private fun getDevices(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getDevicesHighScoringUseCase.invoke(
                GetDevicesHighScoringRequest(
                    currentPage = page,
                    startDate = devicesHighScoringReport.startDate
                )
            ).onSuccess { result ->
                currentPage = result.currentPage?.toIntOrNull() ?: 1
                totalPages = result.totalPages ?: 1
                _devicesHighScoringList.value += result.data ?: emptyList()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}