package com.example.weatec.features.reports.presentation.system_report

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.exportPdfFile
import com.example.weatec.features.reports.data.SystemReportData
import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.domain.usecase.GetSystemReportUseCase
import com.example.weatec.features.reports.navigation.SystemReport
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

data class SystemReportState(

    val dataState: DataState = DataState.Idle,
    val systemReportData: List<SystemReportData> = emptyList(),

    )
