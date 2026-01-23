package com.weatec.weatecportalv3.features.reports.presentation.urls_vs_incidents_report

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.generatePdfFile
import com.weatec.weatecportalv3.features.reports.data.ReportData
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetUrlsVsIncidentsReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.navigation.UrlsVsIncidentsReport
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
class UrlsVsIncidentsReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getUrlsVsIncidentsReportUseCase: GetUrlsVsIncidentsReportUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    private val urlsVsIncidentsRoute: UrlsVsIncidentsReport = savedStateHandle.toRoute<UrlsVsIncidentsReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), urlsVsIncidentsRoute.requestData)

    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

    private var _urlsVsIncidentsState = MutableStateFlow(UrlsVsIncidentsState())
    val urlsVsIncidentsState = _urlsVsIncidentsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getUrlsVsIncidentsReport(getReportRequest)
    }

    private fun getUrlsVsIncidentsReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setUrlsVsIncidentsState(DataState.Loading, null)
            getUrlsVsIncidentsReportUseCase.invoke(request)
                .onSuccess { result ->
                    setUrlsVsIncidentsState(DataState.Success, result)
                }.onFailure { error ->
                    setUrlsVsIncidentsState(DataState.Error(error.message ?: "No record found"), null)
                }
        }
    }

    private suspend fun setUrlsVsIncidentsState(state: DataState, data: ReportData?) {
        dataStateMutex.withLock {
            _urlsVsIncidentsState.update {
                it.copy(dataState = state, data = data)
            }
        }
    }

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _urlsVsIncidentsState.update {
                it.copy(sendEmailState = state)
            }
        }
    }


    fun generatePdf(context: Context) {
        if (cachedPdf == null){
            viewModelScope.launch(Dispatchers.IO) {
                setSendEmailState(DataState.Loading)
                try {
//                    cachedPdf = generatePdfFile(
//                        context,
//                        _incidentAnalysisState.value.incidentAnalysisData,
//                        title = "Incident Analysis Report",
//                        dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
//                        headers = listOf("Types", "Count"),
//                        includeHeaders = true,
//                        fileName = "incident_analysis_report"
//                    ) { item ->
//                        mapOf(
//                            "Types" to item.name,
//                            "Count" to item.count
//                        )
//                    }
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


}

data class UrlsVsIncidentsState(

    val sendEmailState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val data: ReportData? = null,

    )
