package com.weatec.weatecportalv3.features.reports.presentation.system_report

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
import com.weatec.weatecportalv3.features.reports.data.SystemReportData
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetSystemReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.navigation.SystemReport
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
class SystemReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getSystemReportUseCase: GetSystemReportUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)
    private val systemReport: SystemReport = savedStateHandle.toRoute<SystemReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), systemReport.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

    private var _systemReportState = MutableStateFlow(SystemReportState())
    val systemReportState = _systemReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getSystemReport(getReportRequest)
    }

    private fun getSystemReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setSystemReportState(DataState.Loading, emptyList())
            getSystemReportUseCase.invoke(request)
                .onSuccess { result ->
                    setSystemReportState(DataState.Success, result)
                }.onFailure { error ->
                    setSystemReportState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setSystemReportState(state: DataState, data: List<SystemReportData>) {
        dataStateMutex.withLock {
            _systemReportState.update {
                it.copy( dataState = state, systemReportData = data )
            }
        }
    }

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _systemReportState.update {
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
                        _systemReportState.value.systemReportData,
                        title = "System Report",
                        dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf(
                            "Month",
                            "Users",
                            "Devices",
                            "URL/Month",
                            "URL/Day",
                            "Incdt/Month",
                            "Percent",
                            "Sent To Local",
                        ),
                        includeHeaders = true,
                        fileName = "system_report"
                    ) { item ->
                        mapOf(
                            "Month" to item.month,
                            "Users" to item.users,
                            "Devices" to item.devices,
                            "URL/Month" to item.urls,
                            "URL/Day" to item.urlsDay,
                            "Incdt/Month" to item.incidents,
                            "Percent" to item.percent,
                            "Sent To Local" to item.sentToLocal,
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


    fun exportPdf(context: Context,uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                exportPdfFileToUri(
                    context,
                    uri = uri,
                    _systemReportState.value.systemReportData,
                    title = "System Report",
                    dateRange = "",
                    headers = listOf(
                        "Month",
                        "Users",
                        "Devices",
                        "URL/Month",
                        "URL/Day",
                        "Incdt/Month",
                        "Percent",
                        "Sent To Local",
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Month" to item.month,
                        "Users" to item.users,
                        "Devices" to item.devices,
                        "URL/Month" to item.urls,
                        "URL/Day" to item.urlsDay,
                        "Incdt/Month" to item.incidents,
                        "Percent" to item.percent,
                        "Sent To Local" to item.sentToLocal,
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
                    data = _systemReportState.value.systemReportData,
                    headers = listOf(
                        "Month",
                        "Users",
                        "Devices",
                        "URL/Month",
                        "URL/Day",
                        "Incdt/Month",
                        "Percent",
                        "Sent To Local",
                    ),
                    sheetName = "System Report",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Month" to item.month,
                        "Users" to item.users,
                        "Devices" to item.devices,
                        "URL/Month" to item.urls,
                        "URL/Day" to item.urlsDay,
                        "Incdt/Month" to item.incidents,
                        "Percent" to item.percent,
                        "Sent To Local" to item.sentToLocal,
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

data class SystemReportState(

    val sendEmailState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val systemReportData: List<SystemReportData> = emptyList(),

    )
