package com.weatec.weatecportalv3.features.reports.presentation.system_report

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
import com.weatec.weatecportalv3.features.reports.data.SystemReportData
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetSystemReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.SystemReport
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
class SystemReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getSystemReportUseCase: GetSystemReportUseCase,
) : ViewModel() {
    private val systemReport: SystemReport = savedStateHandle.toRoute<SystemReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), systemReport.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)

    private var _systemReportState = MutableStateFlow(SystemReportState())
    val systemReportState = _systemReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getSystemReport(getReportRequest)
    }

    private fun getSystemReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setSystemReportState(DataState.Loading, emptyList())
            getSystemReportUseCase.invoke(request)
                .onSuccess { result ->
                    setSystemReportState(DataState.Success, result)
                }.onFailure { error ->
                    setSystemReportState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setSystemReportState(state: DataState, data: List<SystemReportData>) {
        dataStateMutex.withLock {
            _systemReportState.update {
                it.copy( dataState = state, systemReportData = data )
            }
        }
    }

    fun exportPdf(context: Context) {
        if (_systemReportState.value.systemReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true

                try {
                    exportPdfFile(
                        context,
                        _systemReportState.value.systemReportData,
                        fileName = "system_report",
                        title = "System Report",
                        dateRange = "",
                        headers = listOf(
                            "Month",
                            "Users",
                            "Devices",
                            "URL/Month",
                            "URL/Day",
                            "Incdt/Month",
                            "Percent",
                            "Sent To Local",
                        ),
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Month" to item.month,
                            "Users" to item.users,
                            "Devices" to item.devices,
                            "URL/Month" to item.urls,
                            "URL/Day" to item.urlsDay,
                            "Incdt/Month" to item.incidents,
                            "Percent" to item.percent,
                            "Sent To Local" to item.sentToLocal,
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
        if (_systemReportState.value.systemReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
                        data = _systemReportState.value.systemReportData,
                        headers = listOf(
                            "Month",
                            "Users",
                            "Devices",
                            "URL/Month",
                            "URL/Day",
                            "Incdt/Month",
                            "Percent",
                            "Sent To Local",
                        ),
                        fileName = "system_report",
                        sheetName = "System Report",
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Month" to item.month,
                            "Users" to item.users,
                            "Devices" to item.devices,
                            "URL/Month" to item.urls,
                            "URL/Day" to item.urlsDay,
                            "Incdt/Month" to item.incidents,
                            "Percent" to item.percent,
                            "Sent To Local" to item.sentToLocal,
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

data class SystemReportState(

    val dataState: DataState = DataState.Idle,
    val systemReportData: List<SystemReportData> = emptyList(),

    )
