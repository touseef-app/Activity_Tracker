package com.example.weatec.features.reports.presentation.wmrc_time_report

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.WmrcTimeData
import com.example.weatec.features.reports.domain.usecase.GetWmrcResponseTimeUseCase
import com.example.weatec.features.reports.navigation.WmrcResponseTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class WmrcResponseTimeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getWmrcResponseTimeUseCase: GetWmrcResponseTimeUseCase,
) : ViewModel() {
    private val wmrcResponseTime: WmrcResponseTime = savedStateHandle.toRoute<WmrcResponseTime>()
    val getReportRequest = Json.decodeFromString(GetReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)

    private var _wmrcResponseTimeState = MutableStateFlow(WmrcResponseTimeState())
    val wmrcResponseTimeState = _wmrcResponseTimeState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getWmrcResponseTimeReport(getReportRequest)
    }

    private fun getWmrcResponseTimeReport(request: GetReportRequest) {
        viewModelScope.launch {
            setWmrcResponseTimeState(DataState.Loading, emptyList())
            getWmrcResponseTimeUseCase.invoke(request)
                .onSuccess { result ->
                    setWmrcResponseTimeState(DataState.Success, result)
                }.onFailure { error ->
                    setWmrcResponseTimeState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setWmrcResponseTimeState(state: DataState, data: List<WmrcTimeData>) {
        dataStateMutex.withLock {
            _wmrcResponseTimeState.update {
                it.copy(dataState = state, wmrcResponseTimeReportData = data)
            }
        }
    }

}

data class WmrcResponseTimeState(

    val dataState: DataState = DataState.Idle,
    val wmrcResponseTimeReportData: List<WmrcTimeData> = emptyList(),

    )
