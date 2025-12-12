package com.weatec.weatecportalv3.features.reports.presentation.score_adjustment_analysis

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetScoreAdjReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.ScoreAdjustmentAnalysis
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.createPdfFromCsvStream
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportCsvUseCase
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
class ScoreAdjAnalysisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getScoreAdjReportUseCase: GetScoreAdjReportUseCase,
    private val exportCsvUseCase: ExportCsvUseCase,
) : ViewModel() {
    private val scoreAdjAnalysisRoute: ScoreAdjustmentAnalysis =
        savedStateHandle.toRoute<ScoreAdjustmentAnalysis>()
    val getReportRequest =
        Json.decodeFromString(DetailedReportRequest.serializer(), scoreAdjAnalysisRoute.requestData)

    val showLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var cachedCsvFile: File? = null
    private val csvMutex = Mutex()

    private var _scoreAjdReportState = MutableStateFlow(ScoreAjdReportState())
    val scoreAjdReportState = _scoreAjdReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getScoreAdjReport(getReportRequest.copy(page = currentPage, perPage = AppConstants.PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value ) {
            getScoreAdjReport(getReportRequest.copy(page = currentPage + 1, perPage = AppConstants.PER_PAGE))
        }
    }

    private fun getScoreAdjReport(request: DetailedReportRequest) {
        viewModelScope.launch {
            setScoreAdjAnalysisState(DataState.Loading, emptyList())
            getScoreAdjReportUseCase.invoke(request.copy(export = "N", pagination = "true"))
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setScoreAdjAnalysisState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setScoreAdjAnalysisState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setScoreAdjAnalysisState(state: DataState, data: List<Incident>) {
        dataStateMutex.withLock {
            _scoreAjdReportState.update {
                it.copy(dataState = state, scoreAdjReportData = it.scoreAdjReportData + data)
            }
        }
    }


    private suspend fun getCsvTempFile(context: Context): File {
        return csvMutex.withLock {
            cachedCsvFile?.let { cached ->
                return@withLock cached
            }

            val response = exportCsvUseCase.invoke(
                request = getReportRequest.copy(export = "Y", pagination = "false")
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
                    _scoreAjdReportState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                    title = "Score Adjustment Analysis Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    tableHeaders = listOf(
                        "Date",
                        "User Name",
                        "Incident Name",
                        "Description",
                        "Score Change",
                        "Current Score",
                        "Current Status"
                    )
                )
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _scoreAjdReportState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                    _scoreAjdReportState.value.scoreAdjReportData,
                    title = "Score Adjustment Analysis Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    headers = listOf(
                        "Date",
                        "User Name",
                        "Incident Name",
                        "Description",
                        "Score Change",
                        "Current Score",
                        "Current Status"
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Date" to item.createdAt,
                        "User Name" to item.userName,
                        "Incident Name" to item.name,
                        "Description" to item.description,
                        "Score Change" to item.scoreChangeTotal,
                        "Current Score" to item.score,
                        "Current Status" to item.status,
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
                    data = _scoreAjdReportState.value.scoreAdjReportData,
                    headers = listOf(
                        "Date",
                        "User Name",
                        "Incident Name",
                        "Description",
                        "Score Change",
                        "Current Score",
                        "Current Status"
                    ),
                    sheetName = "Score Adjustment",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Date" to item.createdAt,
                        "User Name" to item.userName,
                        "Incident Name" to item.name,
                        "Description" to item.description,
                        "Score Change" to item.scoreChangeTotal,
                        "Current Score" to item.score,
                        "Current Status" to item.status,
                    )
                }
            } catch (e:Exception){
                AppToast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                println(e.message)
            }finally {
                showExcelLoader.value = false
            }
        }
    }
    */

}

data class ScoreAjdReportState(

    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val scoreAdjReportData: List<Incident> = emptyList(),

    )
