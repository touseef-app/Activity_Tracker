package com.example.weatec.features.reports.presentation.specific_app_user_report

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.exportExcelFile
import com.example.weatec.core.utils.exportPdfFile
import com.example.weatec.features.reports.data.SpecificAppUserReportData
import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.domain.usecase.GetSpecificAppUserReportUseCase
import com.example.weatec.features.reports.navigation.SpecificAppUserReport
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
class SpecificAppUserReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getSpecificAppUserReportUseCase: GetSpecificAppUserReportUseCase,
) : ViewModel() {
    private val specificAppUserReport: SpecificAppUserReport = savedStateHandle.toRoute<SpecificAppUserReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), specificAppUserReport.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)

    private var _specificAppUserReportState = MutableStateFlow(SpecificAppUserState())
    val specificAppUserReportState = _specificAppUserReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getSpecificAppUserReport(getReportRequest)
    }

    private fun getSpecificAppUserReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setSpecificAppUserReportState(DataState.Loading, null)
            getSpecificAppUserReportUseCase.invoke(request)
                .onSuccess { result ->
                    setSpecificAppUserReportState(DataState.Success, result)
                }.onFailure { error ->
                    setSpecificAppUserReportState(
                        DataState.Error(error.message ?: "No record found"), null)
                }
        }
    }

    private suspend fun setSpecificAppUserReportState(state: DataState, data: SpecificAppUserReportData?) {
        dataStateMutex.withLock {
            _specificAppUserReportState.update {
                it.copy( dataState = state, data = data )
            }
        }
    }
/*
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
                    ){ item ->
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
                    println(e.message)
                } finally {
                    showPdfLoader.value = false
                }
            }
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
                    println(e.message)
                } finally {
                    showExcelLoader.value = false
                }
            }
        }
    }*/

}

data class SpecificAppUserState(

    val dataState: DataState = DataState.Idle,
    val data: SpecificAppUserReportData? = null,

    )
