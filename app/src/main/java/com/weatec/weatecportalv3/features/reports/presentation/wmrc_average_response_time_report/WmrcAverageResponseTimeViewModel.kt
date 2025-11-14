package com.weatec.weatecportalv3.features.reports.presentation.wmrc_average_response_time_report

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
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.WmrcAvgResponseTimeData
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
import javax.inject.Inject

@HiltViewModel
class WmrcAverageResponseTimeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getWmrcAvgResponseTimeUseCase: GetWmrcAvgResponseTimeUseCase,
) : ViewModel() {
    private val wmrcResponseTime: WmrcAverageResponseTimeReport = savedStateHandle.toRoute<WmrcAverageResponseTimeReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

    private var _wmrcAvgResponseTimeState = MutableStateFlow(WmrcAvgResponseTimeState())
    val wmrcAvgResponseTimeState = _wmrcAvgResponseTimeState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getWmrcResponseTimeReport(getReportRequest)
    }

    private fun getWmrcResponseTimeReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setWmrcResponseTimeState(DataState.Loading, emptyList())
            getWmrcAvgResponseTimeUseCase.invoke(request)
                .onSuccess { result ->
                    setWmrcResponseTimeState(DataState.Success, result)
                }.onFailure { error ->
                    setWmrcResponseTimeState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setWmrcResponseTimeState(state: DataState, data: List<WmrcAvgResponseTimeData>) {
        dataStateMutex.withLock {
            _wmrcAvgResponseTimeState.update {
                it.copy(dataState = state, wmrcAvgResponseTimeReportData = data)
            }
        }
    }

    fun exportPdf(context: Context) {
        if (_wmrcAvgResponseTimeState.value.wmrcAvgResponseTimeReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true

                try {
                    exportPdfFile(
                        context,
                        _wmrcAvgResponseTimeState.value.wmrcAvgResponseTimeReportData,
                        fileName = "wmrc_avg_response_time_report",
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
        if (_wmrcAvgResponseTimeState.value.wmrcAvgResponseTimeReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
                        data = _wmrcAvgResponseTimeState.value.wmrcAvgResponseTimeReportData,
                        headers = listOf(
                            "User Id",
                            "WMRC Name",
                            "Avg Response Seconds",
                            "Avg Response Time",
                        ),
                        fileName = "wmrc_avg_response_time",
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
                    Toast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                    println(e.message)
                } finally {
                    showExcelLoader.value = false
                }
            }
        } else{
            Toast.makeText(context, "No data to export", Toast.LENGTH_LONG).show()
        }
    }

}

data class WmrcAvgResponseTimeState(

    val dataState: DataState = DataState.Idle,
    val wmrcAvgResponseTimeReportData: List<WmrcAvgResponseTimeData> = emptyList(),

    )
