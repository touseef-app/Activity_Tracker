package com.weatec.weatecportalv3.features.reports.presentation.open_incidents_per_wmrc_report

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
import com.weatec.weatecportalv3.features.reports.data.api.OpenIncidentsWmrctData
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetOpenIncidentsPerWmrcUseCase
import com.weatec.weatecportalv3.features.reports.navigation.OpenIncPerWmrcReport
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
class OpenIncidentsPerWmrcViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getOpenIncidentsPerWmrcUseCase: GetOpenIncidentsPerWmrcUseCase,
) : ViewModel() {
    private val wmrcResponseTime: OpenIncPerWmrcReport = savedStateHandle.toRoute<OpenIncPerWmrcReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

    private var _openIncidentsState = MutableStateFlow(OpenIncidentsReportState())
    val openIncidentsState = _openIncidentsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getOpenIncidentsReport(getReportRequest)
    }

    private fun getOpenIncidentsReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setOpenIncidentsReportState(DataState.Loading, emptyList())
            getOpenIncidentsPerWmrcUseCase.invoke(request)
                .onSuccess { result ->
                    setOpenIncidentsReportState(DataState.Success, result)
                }.onFailure { error ->
                    setOpenIncidentsReportState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setOpenIncidentsReportState(state: DataState, data: List<OpenIncidentsWmrctData>) {
        dataStateMutex.withLock {
            _openIncidentsState.update {
                it.copy(dataState = state, openIncidentsData = data)
            }
        }
    }

    fun exportPdf(context: Context) {
        if (_openIncidentsState.value.openIncidentsData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true

                try {
                    exportPdfFile(
                        context,
                        _openIncidentsState.value.openIncidentsData,
                        fileName = "open_incidents_per_wmrc_report",
                        title = "Open incidents Per WMRC Report",
                        dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf(
                            "WMRC User Id",
                            "WMRC User Name",
                            "Open Incidents",
                        ),
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "WMRC User Id" to item.wmrcUserId,
                            "WMRC User Name" to item.wmrcUserName,
                            "Open Incidents" to item.openIncidents,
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
        if (_openIncidentsState.value.openIncidentsData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
                        data = _openIncidentsState.value.openIncidentsData,
                        headers = listOf(
                            "WMRC User Id",
                            "WMRC User Name",
                            "Open Incidents",
                        ),
                        fileName = "open_incidents_per_wmrc_report",
                        sheetName = "Open incidents Per WMRC Report",
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "WMRC User Id" to item.wmrcUserId,
                            "WMRC User Name" to item.wmrcUserName,
                            "Open Incidents" to item.openIncidents,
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

data class OpenIncidentsReportState(

    val dataState: DataState = DataState.Idle,
    val openIncidentsData: List<OpenIncidentsWmrctData> = emptyList(),

    )
