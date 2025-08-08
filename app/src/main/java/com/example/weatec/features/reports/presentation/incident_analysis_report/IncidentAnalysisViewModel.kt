package com.example.weatec.features.reports.presentation.incident_analysis_report

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.exportPdfFile
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.domain.usecase.GetIncidentAnalysisReportUseCase
import com.example.weatec.features.reports.navigation.IncidentAnalysis
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class IncidentAnalysisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getIncidentAnalysisReportUseCase: GetIncidentAnalysisReportUseCase,
) : ViewModel() {
    private val incidentAnalysis: IncidentAnalysis = savedStateHandle.toRoute<IncidentAnalysis>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), incidentAnalysis.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)

    private var _incidentAnalysisState = MutableStateFlow(IncidentAnalysisState())
    val incidentAnalysisState = _incidentAnalysisState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getIncidentAnalysisReport(getReportRequest)
    }

    private fun getIncidentAnalysisReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setIncidentAnalysisState(DataState.Loading, emptyList())
            getIncidentAnalysisReportUseCase.invoke(request)
                .onSuccess { result ->
                    setIncidentAnalysisState(DataState.Success, result)
                }.onFailure { error ->
                    setIncidentAnalysisState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setIncidentAnalysisState(state: DataState, data: List<ReportData>) {
        dataStateMutex.withLock {
            _incidentAnalysisState.update {
                it.copy(incidentAnalysisState = state, incidentAnalysisData = data)
            }
        }
    }

    fun <T> exportPdf(
        context: Context,
        data: List<T>,
        fileName: String,
        title: String = "Exported Data",
        dateRange: String,
        headers: List<String>? = null,
        includeHeaders: Boolean = true,
        rowMapper: (T) -> Map<String, Any?>
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                exportPdfFile(
                    context = context,
                    data = data,
                    fileName = fileName,
                    title = title,
                    dateRange = dateRange,
                    headers = headers,
                    includeHeaders = includeHeaders,
                    rowMapper = rowMapper
                )
            } finally {
                showPdfLoader.value = false
            }
        }
    }

}

data class IncidentAnalysisState(

    val incidentAnalysisState: DataState = DataState.Idle,
    val incidentAnalysisData: List<ReportData> = emptyList(),

    )
