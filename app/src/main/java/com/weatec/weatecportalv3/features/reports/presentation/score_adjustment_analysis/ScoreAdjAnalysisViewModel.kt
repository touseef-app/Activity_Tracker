package com.weatec.weatecportalv3.features.reports.presentation.score_adjustment_analysis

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
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetScoreAdjReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.ScoreAdjustmentAnalysis
import com.weatec.weatecportalv3.core.utils.AppConstants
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
class ScoreAdjAnalysisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getScoreAdjReportUseCase: GetScoreAdjReportUseCase,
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
            getScoreAdjReportUseCase.invoke(request)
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

    fun exportPdf(context: Context) {
        if (_scoreAjdReportState.value.scoreAdjReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true
                try {
                    exportPdfFile(
                        context,
                        _scoreAjdReportState.value.scoreAdjReportData,
                        fileName = "score_adjustment_analysis",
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
        if (_scoreAjdReportState.value.scoreAdjReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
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
                        fileName = "score_adjustment_report",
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
                    Toast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                    println(e.message)
                }finally {
                    showExcelLoader.value = false
                }
            }
        } else{
            Toast.makeText(context, "No data to export", Toast.LENGTH_LONG).show()
        }
    }

}

data class ScoreAjdReportState(

    val dataState: DataState = DataState.Idle,
    val scoreAdjReportData: List<Incident> = emptyList(),

    )
