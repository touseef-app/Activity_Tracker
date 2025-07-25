package com.example.weatec.features.reports.presentation.processed_incidents

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ProcessedIncidentReport
import com.example.weatec.features.reports.domain.usecase.GetProcessedIncidentsReportUseCase
import com.example.weatec.features.reports.navigation.ProcessedIncidents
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
class ProcessedIncidentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProcessedIncidentsReportUseCase: GetProcessedIncidentsReportUseCase,
) : ViewModel() {
    private val wmrcResponseTime: ProcessedIncidents = savedStateHandle.toRoute<ProcessedIncidents>()
    val getReportRequest = Json.decodeFromString(GetReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)

    private var _processedIncidentsState = MutableStateFlow(ProcessedIncidentsState())
    val processedIncidentsState = _processedIncidentsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getWmrcResponseTimeReport(getReportRequest)
    }

    private fun getWmrcResponseTimeReport(request: GetReportRequest) {
        viewModelScope.launch {
            setProcessedIncidentsState(DataState.Loading, emptyList())
            getProcessedIncidentsReportUseCase.invoke(request)
                .onSuccess { result ->
                    setProcessedIncidentsState(DataState.Success, result)
                }.onFailure { error ->
                    setProcessedIncidentsState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setProcessedIncidentsState(state: DataState, data: List<ProcessedIncidentReport>) {
        var summaryReport: ProcessedIncidentReport? = null
        if (data.isNotEmpty()){
            summaryReport = ProcessedIncidentReport(
                userId = null,
                name = "Total",
                sendToLocal = data.sumOf { it.sendToLocal ?: 0 },
                scoreAdjusted = data.sumOf { it.scoreAdjusted ?: 0 },
                total = data.sumOf { it.total ?: 0 }
            )
        }

        dataStateMutex.withLock {
            _processedIncidentsState.update {
                it.copy(dataState = state, processedIncidentsStateData = data, total = summaryReport)
            }
        }
    }

}

data class ProcessedIncidentsState(

    val dataState: DataState = DataState.Idle,
    val processedIncidentsStateData: List<ProcessedIncidentReport> = emptyList(),

    val total: ProcessedIncidentReport? = null

    )
