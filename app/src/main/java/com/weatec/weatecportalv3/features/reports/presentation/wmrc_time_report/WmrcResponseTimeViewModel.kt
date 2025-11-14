package com.weatec.weatecportalv3.features.reports.presentation.wmrc_time_report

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
import com.weatec.weatecportalv3.features.reports.data.api.WmrcTimeData
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetWmrcResponseTimeUseCase
import com.weatec.weatecportalv3.features.reports.navigation.WmrcResponseTime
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
class WmrcResponseTimeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getWmrcResponseTimeUseCase: GetWmrcResponseTimeUseCase,
) : ViewModel() {
    private val wmrcResponseTime: WmrcResponseTime = savedStateHandle.toRoute<WmrcResponseTime>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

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

    fun exportPdf(context: Context) {
        if (_wmrcResponseTimeState.value.wmrcResponseTimeReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true

                try {
                    exportPdfFile(
                        context,
                        _wmrcResponseTimeState.value.wmrcResponseTimeReportData,
                        fileName = "wmrc_response_time_report",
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
        if (_wmrcResponseTimeState.value.wmrcResponseTimeReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
                        data = _wmrcResponseTimeState.value.wmrcResponseTimeReportData,
                        headers = listOf(
                            "All WMRC Response Time",
                            "Selected WMRC Response Time"
                        ),
                        fileName = "wmrc_response_time",
                        sheetName = "Wmrc Response Time",
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "All WMRC Response Time" to item.allWmrcTime,
                            "Selected WMRC Response Time" to item.myWmrcTime,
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

data class WmrcResponseTimeState(

    val dataState: DataState = DataState.Idle,
    val wmrcResponseTimeReportData: List<WmrcTimeData> = emptyList(),

    )
