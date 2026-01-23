package com.weatec.weatecportalv3.features.reports.presentation.incident_analysis_report

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.exportExcelFileToUri
import com.weatec.weatecportalv3.core.utils.exportPdfFileToUri
import com.weatec.weatecportalv3.core.utils.generatePdfFile
import com.weatec.weatecportalv3.features.reports.data.IncidentCountReportItem
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.toIncidentCountReportItem
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetIncidentAnalysisReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.navigation.IncidentAnalysis
import com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog.SendEmailDialogViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject

@HiltViewModel
class IncidentAnalysisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getIncidentAnalysisReportUseCase: GetIncidentAnalysisReportUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    private val incidentAnalysis: IncidentAnalysis = savedStateHandle.toRoute<IncidentAnalysis>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), incidentAnalysis.requestData)

    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

    private var _incidentAnalysisState = MutableStateFlow(IncidentAnalysisState())
    val incidentAnalysisState = _incidentAnalysisState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getIncidentAnalysisReport(getReportRequest)
    }

    fun toggleItem(code: String) {
        val updated = _incidentAnalysisState.value.incidentAnalysisData.map {
            if (it.code == code) it.copy(enabled = !it.enabled) else it
        }

        _incidentAnalysisState.update {
            it.copy(incidentAnalysisData = updated)
        }
    }
    private fun getIncidentAnalysisReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setIncidentAnalysisState(DataState.Loading, emptyList())
            getIncidentAnalysisReportUseCase.invoke(request)
                .onSuccess { result ->
                    val data: List<IncidentCountReportItem> = result.map { it.toIncidentCountReportItem() }
                    setIncidentAnalysisState(DataState.Success, data)
                }.onFailure { error ->
                    setIncidentAnalysisState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setIncidentAnalysisState(state: DataState, data: List<IncidentCountReportItem>) {
        dataStateMutex.withLock {
            _incidentAnalysisState.update {
                it.copy(incidentAnalysisState = state, incidentAnalysisData = data)
            }
        }
    }

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _incidentAnalysisState.update {
                it.copy(sendEmailState = state)
            }
        }
    }


    fun generatePdf(context: Context) {
        if (cachedPdf == null){
            viewModelScope.launch(Dispatchers.IO) {
                setSendEmailState(DataState.Loading)
                try {
                    cachedPdf = generatePdfFile(
                        context,
                        _incidentAnalysisState.value.incidentAnalysisData,
                        title = "Incident Analysis Report",
                        dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf("Types", "Count"),
                        includeHeaders = true,
                        fileName = "incident_analysis_report"
                    ) { item ->
                        mapOf(
                            "Types" to item.name,
                            "Count" to item.count
                        )
                    }
                    if (cachedPdf != null){
                        setSendEmailState(DataState.Success)
                        showEmailDialog.value = true
                    }else{
                        setSendEmailState(DataState.Error("Failed to generate pdf"))
                    }
                } catch (e:Exception){
                    setSendEmailState(DataState.Error(e.message.toString()))
                    println(e.message)
                }
            }
        } else{
            showEmailDialog.value = true
        }
    }

    fun exportPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true
            try {
                exportPdfFileToUri(
                    context,
                    uri = uri,
                    _incidentAnalysisState.value.incidentAnalysisData,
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
                AppToast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                println(e.message)
            } finally {
                showPdfLoader.value = false
            }
        }
    }

    fun exportExcel(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showExcelLoader.value = true
            try {
                exportExcelFileToUri(
                    context = context,
                    uri = uri,
                    data = _incidentAnalysisState.value.incidentAnalysisData,
                    headers = null,
                    sheetName = "Incident Analysis",
                    includeHeaders = false
                ) { item ->
                    mapOf(
                        "name" to item.name,
                        "count" to item.count
                    )
                }
            } catch (e:Exception){
                AppToast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                println(e.message)
            } finally {
                showExcelLoader.value = false
            }
        }
    }

}

data class IncidentAnalysisState(

    val incidentAnalysisState: DataState = DataState.Idle,
    val sendEmailState: DataState = DataState.Idle,
    val incidentAnalysisData: List<IncidentCountReportItem> = emptyList(),

    )
