package com.weatec.weatecportalv3.features.reports.presentation.incident_analysis_report

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.exportExcelFile
import com.weatec.weatecportalv3.core.utils.exportPdfFile
import com.weatec.weatecportalv3.features.reports.data.ReportData
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetIncidentAnalysisReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.IncidentAnalysis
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
    val showExcelLoader = mutableStateOf(false)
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

    fun exportPdf(context: Context) {
        if (_incidentAnalysisState.value.incidentAnalysisData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true
                try {
                    exportPdfFile(
                        context,
                        _incidentAnalysisState.value.incidentAnalysisData,
                        fileName = "incident_analysis_report",
                        title = "Incident Analysis Report",
                        dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf("Types", "Count"),
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Types" to item.name,
                            "Count" to item.count
                        )
                    }
                } catch (e:Exception){
                    Toast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                    println(e.message)
                } finally {
                    showPdfLoader.value = false
                }
            }
        } else{
            Toast.makeText(context, "No data to export", Toast.LENGTH_LONG).show()
        }
    }

    fun exportExcel(context: Context) {
        if (_incidentAnalysisState.value.incidentAnalysisData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
                        data = _incidentAnalysisState.value.incidentAnalysisData,
                        headers = null,
                        fileName = "incident_analysis_report",
                        sheetName = "Incident Analysis",
                        includeHeaders = false
                    ) { item ->
                        mapOf(
                            "name" to item.name,
                            "count" to item.count
                        )
                    }
                } catch (e:Exception){
                    Toast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                    println(e.message)
                } finally {
                    showExcelLoader.value = false
                }
            }
        } else{
            Toast.makeText(context, "No data to export", Toast.LENGTH_LONG).show()
        }
    }

}

data class IncidentAnalysisState(

    val incidentAnalysisState: DataState = DataState.Idle,
    val incidentAnalysisData: List<ReportData> = emptyList(),

    )
