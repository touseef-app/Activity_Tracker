package com.weatec.weatecportalv3.features.reports.presentation.processed_incidents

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
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedIncidentReport
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedLocalIncidentItem
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedLocalIncidentReport
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetProcessedIncidentsReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetProcessedLocalIncidentsReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.navigation.ProcessedIncidents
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
class ProcessedIncidentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProcessedIncidentsReportUseCase: GetProcessedIncidentsReportUseCase,
    private val getProcessedLocalIncidentsReportUseCase: GetProcessedLocalIncidentsReportUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)
    private val processedIncidents: ProcessedIncidents = savedStateHandle.toRoute<ProcessedIncidents>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), processedIncidents.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

    private var _processedIncidentsState = MutableStateFlow(ProcessedIncidentsState())
    val processedIncidentsState = _processedIncidentsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        if (getReportRequest.code == "localIncidentsProcessedByWmrc"){
            getProcessedLocalIncidentsReport(getReportRequest)
        } else{
            getProcessedIncidentsReport(getReportRequest)
        }
    }

    private fun getProcessedIncidentsReport(request: BasicReportRequest) {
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
                it.copy(dataState = state, processedIncidentsData = data, total = summaryReport)
            }
        }
    }

    private fun getProcessedLocalIncidentsReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setProcessedLocalIncidentsState(DataState.Loading, null)
            getProcessedLocalIncidentsReportUseCase.invoke(request)
                .onSuccess { result ->
                    setProcessedLocalIncidentsState(DataState.Success, result)
                }.onFailure { error ->
                    setProcessedLocalIncidentsState(DataState.Error(error.message ?: "No record found"), null)
                }
        }
    }

    private suspend fun setProcessedLocalIncidentsState(state: DataState, data: ProcessedLocalIncidentReport?) {
        var summaryReport: ProcessedLocalIncidentItem? = null
        if (data?.items?.isNotEmpty() == true){
            summaryReport = ProcessedLocalIncidentItem(
                incidentClosed = data.items.sumOf { it.incidentClosed ?: 0 },
                newIncidents = data.items.sumOf { it.newIncidents ?: 0 },
                totalIncidents = data.items.sumOf { it.totalIncidents ?: 0 },
                remainingIncidents = data.items.sumOf { it.remainingIncidents ?: 0 },
            )
        }

        dataStateMutex.withLock {
            _processedIncidentsState.update {
                it.copy(processedLocalIncidentsState = state, processedLocalIncidentsData = data, totalProcessedLocalIncident = summaryReport)
            }
        }
    }

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _processedIncidentsState.update {
                it.copy(sendEmailState = state)
            }
        }
    }


    fun generatePdf(context: Context) {
        if (cachedPdf == null){
            viewModelScope.launch(Dispatchers.IO) {
                setSendEmailState(DataState.Loading)
                try {
                    cachedPdf =
                        if(getReportRequest.code == "localIncidentsProcessedByWmrc"){
                            generatePdfFile(
                                context,
                                _processedIncidentsState.value.processedLocalIncidentsData?.items ?: emptyList(),
                                title = "Processed Incident Report",
                                dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                                headers = listOf(
                                    "Congregations",
                                    "Total Incidents",
                                    "Incident Closed",
                                    "Open Incident"
                                ),
                                includeHeaders = true,
                                fileName = "processed_incident_report"
                            ) { item ->
                                mapOf(
                                    "Congregations" to item.name,
                                    "Total Incidents" to item.totalIncidents,
                                    "Incident Closed" to item.incidentClosed,
                                    "Open Incident" to item.newIncidents,
                                )
                            }
                        } else{
                            generatePdfFile(
                                context,
                                _processedIncidentsState.value.processedIncidentsData,
                                title = "Processed Incident Report",
                                dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                                headers = listOf(
                                    "Full Name",
                                    "Sent To Local",
                                    "Adjusted Score",
                                    "Total"
                                ),
                                includeHeaders = true,
                                fileName = "processed_incident_report"
                            ) { item ->
                                mapOf(
                                    "Full Name" to item.name,
                                    "Sent To Local" to item.sendToLocal,
                                    "Adjusted Score" to item.scoreAdjusted,
                                    "Total" to item.total
                                )
                            }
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
                if(getReportRequest.code == "localIncidentsProcessedByWmrc"){
                    exportPdfFileToUri<ProcessedLocalIncidentItem>(
                        context,
                        uri = uri,
                        _processedIncidentsState.value.processedLocalIncidentsData?.items
                            ?: emptyList(),
                        title = "Processed Incident Report",
                        dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf(
                            "Congregations",
                            "Total Incidents",
                            "Incident Closed",
                            "Open Incident"
                        ),
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Congregations" to item.name,
                            "Total Incidents" to item.totalIncidents,
                            "Incident Closed" to item.incidentClosed,
                            "Open Incident" to item.newIncidents,
                        )
                    }
                }
                else {
                    exportPdfFileToUri<ProcessedIncidentReport>(
                        context,
                        uri = uri,
                        _processedIncidentsState.value.processedIncidentsData,
                        title = "Processed Incident Report",
                        dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf(
                            "Full Name",
                            "Sent To Local",
                            "Adjusted Score",
                            "Total"
                        ),
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Full Name" to item.name,
                            "Sent To Local" to item.sendToLocal,
                            "Adjusted Score" to item.scoreAdjusted,
                            "Total" to item.total
                        )
                    }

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

                if(getReportRequest.code == "localIncidentsProcessedByWmrc"){
                    exportExcelFileToUri(
                        context = context,
                        uri = uri,
                        data = _processedIncidentsState.value.processedLocalIncidentsData?.items
                            ?: emptyList(),
                        headers = listOf(
                            "Congregations",
                            "Total Incidents",
                            "Incident Closed",
                            "Open Incident"
                        ),
                        sheetName = "Processed Incident Report",
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Congregations" to item.name,
                            "Total Incidents" to item.totalIncidents,
                            "Incident Closed" to item.incidentClosed,
                            "Open Incident" to item.newIncidents,
                        )
                    }
                }else{
                    exportExcelFileToUri(
                        context = context,
                        uri = uri,
                        data = _processedIncidentsState.value.processedIncidentsData,
                        headers = listOf(
                            "Full Name",
                            "Sent To Local",
                            "Adjusted Score",
                            "Total",
                        ),
                        sheetName = "Processed Incident Report",
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Full Name" to item.name,
                            "Sent To Local" to item.sendToLocal,
                            "Adjusted Score" to item.scoreAdjusted,
                            "Total" to item.total,
                        )
                    }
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

data class ProcessedIncidentsState(

    val sendEmailState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val processedIncidentsData: List<ProcessedIncidentReport> = emptyList(),

    val total: ProcessedIncidentReport? = null,

    val processedLocalIncidentsState: DataState = DataState.Idle,
    val processedLocalIncidentsData: ProcessedLocalIncidentReport? = null,
    val totalProcessedLocalIncident: ProcessedLocalIncidentItem? = null,

    )
