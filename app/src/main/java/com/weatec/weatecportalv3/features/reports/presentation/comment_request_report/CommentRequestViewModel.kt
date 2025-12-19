package com.weatec.weatecportalv3.features.reports.presentation.comment_request_report

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.createPdfFromCsvStream
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.CommentRequestData
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportCsvUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetCommentRequestUseCase
import com.weatec.weatecportalv3.features.reports.navigation.CommentRequestReport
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
class CommentRequestViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCommentRequestUseCase: GetCommentRequestUseCase,
    private val exportCsvUseCase: ExportCsvUseCase,
) : ViewModel() {
    private val wmrcResponseTime: CommentRequestReport = savedStateHandle.toRoute<CommentRequestReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var cachedCsvFile: File? = null
    private val csvMutex = Mutex()
    private var _commentRequestState = MutableStateFlow(CommentRequestState())
    val commentRequestState = _commentRequestState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getCommentRequestReport(getReportRequest, currentPage)
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getCommentRequestReport(request = getReportRequest, page = currentPage + 1)
        }
    }

    private fun getCommentRequestReport(request: BasicReportRequest, page: Int) {
        viewModelScope.launch {
            setCommentRequestState(DataState.Loading, emptyList())
            getCommentRequestUseCase.invoke(request.copy(page = page, perPage = 10/*AppConstants.PER_PAGE*/))
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setCommentRequestState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setCommentRequestState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setCommentRequestState(state: DataState, data: List<CommentRequestData>) {
        dataStateMutex.withLock {
            _commentRequestState.update {
                it.copy(dataState = state, commentRequestReportData = it.commentRequestReportData + data)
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
                    _commentRequestState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                    title = "Comment Request Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    tableHeaders = listOf(
                        "User Id",
                        "WMRC Name",
                        "Comment Request Count",
                    )
                )
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _commentRequestState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                    _commentRequestState.value.commentRequestReportData,
                    title = "Comment Request Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    headers = listOf(
                        "User Id",
                        "WMRC Name",
                        "Comment Request Count",
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "User Id" to item.userId,
                        "WMRC Name" to item.wmrcName,
                        "Comment Request Count" to item.commentRequestCount,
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
                    data = _commentRequestState.value.commentRequestReportData,
                    headers = listOf(
                        "User Id",
                        "WMRC Name",
                        "Comment Request Count",
                    ),
                    sheetName = "Comment Request Report",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "User Id" to item.userId,
                        "WMRC Name" to item.wmrcName,
                        "Comment Request Count" to item.commentRequestCount,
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

data class CommentRequestState(

    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val commentRequestReportData: List<CommentRequestData> = emptyList(),

    )
