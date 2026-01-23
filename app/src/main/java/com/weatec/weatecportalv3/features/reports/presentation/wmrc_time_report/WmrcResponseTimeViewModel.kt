package com.weatec.weatecportalv3.features.reports.presentation.wmrc_time_report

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
import com.weatec.weatecportalv3.features.reports.data.api.WmrcTimeData
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetWmrcResponseTimeUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.navigation.WmrcResponseTime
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
class WmrcResponseTimeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getWmrcResponseTimeUseCase: GetWmrcResponseTimeUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    private val wmrcResponseTime: WmrcResponseTime = savedStateHandle.toRoute<WmrcResponseTime>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)
    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

    private var _wmrcResponseTimeState = MutableStateFlow(WmrcResponseTimeState())
    val wmrcResponseTimeState = _wmrcResponseTimeState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getWmrcResponseTimeReport(getReportRequest)
    }

    private fun getWmrcResponseTimeReport(request: BasicReportRequest) {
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

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _wmrcResponseTimeState.update {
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
                        _wmrcResponseTimeState.value.wmrcResponseTimeReportData,
                        title = "WMRC Response Time Report",
                        dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf("All WMRC Response Time", "Selected WMRC Response Time"),
                        includeHeaders = true,
                        fileName = "wmrc_response_time_report"
                    ) { item ->
                        mapOf(
                            "All WMRC Response Time" to item.allWmrcTime,
                            "Selected WMRC Response Time" to item.myWmrcTime,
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
                    _wmrcResponseTimeState.value.wmrcResponseTimeReportData,
//                        fileName = "wmrc_response_time_report",
                    title = "WRC Response Time Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    headers = listOf(
                        "All WMRC Response Time",
                        "Selected WMRC Response Time"
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "All WMRC Response Time" to item.allWmrcTime,
                        "Selected WMRC Response Time" to item.myWmrcTime,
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
                    data = _wmrcResponseTimeState.value.wmrcResponseTimeReportData,
                    headers = listOf(
                        "All WMRC Response Time",
                        "Selected WMRC Response Time"
                    ),
//                        fileName = "wmrc_response_time",
                    sheetName = "Wmrc Response Time",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "All WMRC Response Time" to item.allWmrcTime,
                        "Selected WMRC Response Time" to item.myWmrcTime,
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

data class WmrcResponseTimeState(

    val sendEmailState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val wmrcResponseTimeReportData: List<WmrcTimeData> = emptyList(),

    )
