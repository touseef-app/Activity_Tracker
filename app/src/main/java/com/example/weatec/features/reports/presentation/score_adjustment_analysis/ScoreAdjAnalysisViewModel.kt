package com.example.weatec.features.reports.presentation.score_adjustment_analysis

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.example.weatec.core.utils.exportPdfFile
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.domain.usecase.GetScoreAdjReportUseCase
import com.example.weatec.features.reports.navigation.ScoreAdjustmentAnalysis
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
    val showPdfLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _scoreAjdReportState = MutableStateFlow(ScoreAjdReportState())
    val scoreAjdReportState = _scoreAjdReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getScoreAdjReport(getReportRequest.copy(page = currentPage, perPage = PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getScoreAdjReport(getReportRequest.copy(page = currentPage + 1, perPage = PER_PAGE))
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

    fun <T> exportPdf(
        context: Context,
        data: List<T>,
        fileName: String,
        title: String = "Exported Data",
        dateRange: String,
        headers: List<String>? = null,
        includeHeaders: Boolean = true,
        rowMapper: (T) -> Map<String, Any?>
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                exportPdfFile(
                    context = context,
                    data = data,
                    fileName = fileName,
                    title = title,
                    dateRange = dateRange,
                    headers = headers,
                    includeHeaders = includeHeaders,
                    rowMapper = rowMapper
                )
            } finally {
                showPdfLoader.value = false
            }
        }
    }

}

data class ScoreAjdReportState(

    val dataState: DataState = DataState.Idle,
    val scoreAdjReportData: List<Incident> = emptyList(),

    )
