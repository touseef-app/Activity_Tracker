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
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.WmrcAvgResponseTimeData
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportCsvUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetWmrcAvgResponseTimeUseCase
import com.weatec.weatecportalv3.features.reports.navigation.WmrcAverageResponseTimeReport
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
) : ViewModel() {
    private val wmrcResponseTime: WmrcAverageResponseTimeReport = savedStateHandle.toRoute<WmrcAverageResponseTimeReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

    var currentPage: Int = 1
    var totalPages: Int = 1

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
                createPdfFromCsvStream(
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

    /*
    fun exportPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                exportPdfFileToUri(
                    context,
                    uri = uri,
                    _wmrcAvgResponseTimeState.value.wmrcAvgResponseTimeReportData,
                    title = "WRC Avg Response Time Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    headers = listOf(
                        "User Id",
                        "WMRC Name",
                        "Avg Response Seconds",
                        "Avg Response Time",
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "User Id" to item.userId,
                        "WMRC Name" to item.wmrcName,
                        "Avg Response Seconds" to item.avgResponseSeconds,
                        "Avg Response Time" to item.avgResponseTime,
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
                    data = _wmrcAvgResponseTimeState.value.wmrcAvgResponseTimeReportData,
                    headers = listOf(
                        "User Id",
                        "WMRC Name",
                        "Avg Response Seconds",
                        "Avg Response Time",
                    ),
                    sheetName = "Wmrc Avg Response Time",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "User Id" to item.userId,
                        "WMRC Name" to item.wmrcName,
                        "Avg Response Seconds" to item.avgResponseSeconds,
                        "Avg Response Time" to item.avgResponseTime,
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
    */

}

data class WmrcAvgResponseTimeState(

    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val wmrcAvgResponseTimeReportData: List<WmrcAvgResponseTimeData> = emptyList(),

    )
