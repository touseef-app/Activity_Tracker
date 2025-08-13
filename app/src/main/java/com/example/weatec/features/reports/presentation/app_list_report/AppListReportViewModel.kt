package com.example.weatec.features.reports.presentation.app_list_report

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.example.weatec.core.utils.exportExcelFile
import com.example.weatec.core.utils.exportPdfFile
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.domain.usecase.GetAppListReportUseCase
import com.example.weatec.features.reports.navigation.AppListReport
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
class AppListReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAppListReportUseCase: GetAppListReportUseCase,
) : ViewModel() {
    private val appListReportRoute: AppListReport = savedStateHandle.toRoute<AppListReport>()
    val getReportRequest =
        Json.decodeFromString(DetailedReportRequest.serializer(), appListReportRoute.requestData)

    val showLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _appListReportState = MutableStateFlow(AppListReportState())
    val appListReportState = _appListReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getAppListReport(getReportRequest.copy(page = currentPage, perPage = PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getAppListReport(getReportRequest.copy(page = currentPage + 1, perPage = PER_PAGE))
        }
    }

    private fun getAppListReport(request: DetailedReportRequest) {
        viewModelScope.launch {
            setAppListReportState(DataState.Loading, emptyList())
            getAppListReportUseCase.invoke(request)
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setAppListReportState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setAppListReportState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setAppListReportState(state: DataState, data: List<App>) {
        dataStateMutex.withLock {
            _appListReportState.update {
                it.copy(dataState = state, apps = it.apps + data)
            }
        }
    }

    /*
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
                            "Current Status"),
                        includeHeaders = true
                    ){ item ->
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
                    println(e.message)
                } finally {
                    showPdfLoader.value = false
                }
            }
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
                            "Current Status"),
                        fileName = "score_adjustment_report",
                        sheetName = "Score Adjustment",
                        includeHeaders = true
                    ){ item ->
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
                    println(e.message)
                }finally {
                    showExcelLoader.value = false
                }
            }
        }
    }*/

}

data class AppListReportState(

    val dataState: DataState = DataState.Idle,
    val apps: List<App> = emptyList(),
    )
