package com.weatec.weatecportalv3.features.reports.presentation.wmrc_average_response_time_report

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.createPdfFromCsvStream
import com.weatec.weatecportalv3.core.utils.exportPdfFromCsvStream
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.WmrcAvgResponseTimeData
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportCsvUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetWmrcAvgResponseTimeUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.navigation.WmrcAverageResponseTimeReport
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
class WmrcAverageResponseTimeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getWmrcAvgResponseTimeUseCase: GetWmrcAvgResponseTimeUseCase,
    private val exportCsvUseCase: ExportCsvUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    private val wmrcResponseTime: WmrcAverageResponseTimeReport = savedStateHandle.toRoute<WmrcAverageResponseTimeReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)

    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)
    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

    var currentPage: Int = 1
    var totalPages: Int = 1

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

    private var cachedCsvFile: File? = null
    private val csvMutex = Mutex()
    private var _wmrcAvgResponseTimeState = MutableStateFlow(WmrcAvgResponseTimeState())
    val wmrcAvgResponseTimeState = _wmrcAvgResponseTimeState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getWmrcResponseTimeReport(getReportRequest, currentPage)
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getWmrcResponseTimeReport(request = getReportRequest, page = currentPage + 1)
        }
    }

    private fun getWmrcResponseTimeReport(request: BasicReportRequest, page: Int) {
        viewModelScope.launch {
            setWmrcResponseTimeState(DataState.Loading, emptyList())
            getWmrcAvgResponseTimeUseCase.invoke(request.copy(page = page, perPage = AppConstants.PER_PAGE))
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setWmrcResponseTimeState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setWmrcResponseTimeState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setWmrcResponseTimeState(state: DataState, data: List<WmrcAvgResponseTimeData>) {
        dataStateMutex.withLock {
            _wmrcAvgResponseTimeState.update {
                it.copy(dataState = state, wmrcAvgResponseTimeReportData = it.wmrcAvgResponseTimeReportData + data)
            }
        }
    }

    private suspend fun getCsvTempFile(context: Context): File {
        return csvMutex.withLock {
            cachedCsvFile?.let { cached ->
                return@withLock cached
            }

            val response = exportCsvUseCase.invoke(
                request = DetailedReportRequest(
                    code = getReportRequest.code,
                    startDate = getReportRequest.startDate,
                    endDate = getReportRequest.endDate,
                    export = "Y",
                    pagination = "false" )
            ).getOrThrow()

            val tempFile = File.createTempFile("export", ".csv", context.cacheDir)

            tempFile.outputStream().use { fileOut ->
                response.byteStream().use { apiStream ->
                    apiStream.copyTo(fileOut)
                }
            }

            cachedCsvFile = tempFile
            tempFile  // last expression in lambda is returned
        }
    }

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _wmrcAvgResponseTimeState.update {
                it.copy(sendEmailState = state)
            }
        }
    }


    fun generatePdf(context: Context) {
        if (cachedPdf != null){
            showEmailDialog.value = true
        } else{
            viewModelScope.launch(Dispatchers.IO) {
                setSendEmailState(DataState.Loading)
                try {
                    val cachedCsv = getCsvTempFile(context)


                    if (cachedPdf == null){

                        cachedPdf = createPdfFromCsvStream(
                            context,
                            cachedCsv.inputStream(),
                            title = "WMRC Average Response Time Report",
                            dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                            tableHeaders = listOf(
                                "User Id",
                                "WMRC Name",
                                "Avg Response Seconds",
                                "Avg Response Time",
                            ),
                            fileName = "WMRC_average_response_time_report_report"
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
        }
    }

    fun saveExportedCsv(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showExcelLoader.value = true

            try {
                val tempFile = getCsvTempFile(context)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    tempFile.inputStream().copyTo(out)  // just copy
                }
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _wmrcAvgResponseTimeState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
                }
            } finally {
                showExcelLoader.value = false
            }
        }
    }

    fun saveExportedCsvAsPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                val tempFile = getCsvTempFile(context)
                exportPdfFromCsvStream(
                    context,
                    tempFile.inputStream(),
                    uri,
                    title = "WMRC Average Response Time Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    tableHeaders = listOf(
                        "User Id",
                        "WMRC Name",
                        "Avg Response Seconds",
                        "Avg Response Time",
                    )
                )
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _wmrcAvgResponseTimeState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
                }
            }
            finally {
                showPdfLoader.value = false
            }
        }
    }

}

data class WmrcAvgResponseTimeState(

    val sendEmailState: DataState = DataState.Idle,
    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val wmrcAvgResponseTimeReportData: List<WmrcAvgResponseTimeData> = emptyList(),

    )
