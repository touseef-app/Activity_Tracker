package com.weatec.weatecportalv3.features.reports.presentation.incident_count_wmrc_group_report

import android.content.Context
import android.net.Uri
import android.widget.Toast

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.exportExcelFileToUri
import com.weatec.weatecportalv3.core.utils.exportPdfFileToUri
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.IncidentCountWmrcGroupData
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetIncidentCountWmrcGroupUseCase
import com.weatec.weatecportalv3.features.reports.navigation.IncidentCountWmrcGroupReport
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
class IncidentCountWmrcGroupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getIncidentCountWmrcGroupUseCase: GetIncidentCountWmrcGroupUseCase,
) : ViewModel() {
    private val wmrcResponseTime: IncidentCountWmrcGroupReport = savedStateHandle.toRoute<IncidentCountWmrcGroupReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _incidentCountWmrcGroupState = MutableStateFlow(IncidentCountWmrcGroupState())
    val incidentCountWmrcGroupState = _incidentCountWmrcGroupState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getIncidentCountWmrcGroup(getReportRequest.copy(page = currentPage, perPage = AppConstants.PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getIncidentCountWmrcGroup(getReportRequest.copy(page = currentPage + 1, perPage = AppConstants.PER_PAGE))
        }
    }

    private fun getIncidentCountWmrcGroup(request: BasicReportRequest) {
        viewModelScope.launch {
            setIncidentCountWmrcGroupState(DataState.Loading, emptyList())
            getIncidentCountWmrcGroupUseCase.invoke(request)
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setIncidentCountWmrcGroupState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setIncidentCountWmrcGroupState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setIncidentCountWmrcGroupState(state: DataState, data: List<IncidentCountWmrcGroupData>) {
        dataStateMutex.withLock {
            _incidentCountWmrcGroupState.update {
                it.copy(dataState = state, incidentCountWmrcGroupData = it.incidentCountWmrcGroupData + data)
            }
        }
    }

    fun exportPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                exportPdfFileToUri(
                    context,
                    uri = uri,
                    _incidentCountWmrcGroupState.value.incidentCountWmrcGroupData,
                    title = "Incident Count WMRC Group Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    headers = listOf(
                        "Group Id",
                        "Group Name",
                        "WMRC Group",
                        "WMRC Group Name",
                        "Status",
                        "Date",
                        "Incident Count",
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Group Id" to item.groupId,
                        "Group Name" to item.groupName,
                        "WMRC Group" to item.wmrcGroup,
                        "WMRC Group Name" to item.wmrcGroupContactName,
                        "Status" to item.refStatusCd,
                        "Date" to item.yearMonth,
                        "Incident Count" to item.incidentCount,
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
                    data = _incidentCountWmrcGroupState.value.incidentCountWmrcGroupData,
                    headers = listOf(
                        "Group Id",
                        "Group Name",
                        "WMRC Group",
                        "WMRC Group Name",
                        "Status",
                        "Date",
                        "Incident Count",
                    ),
                    sheetName = "Open incidents Per WMRC Report",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Group Id" to item.groupId,
                        "Group Name" to item.groupName,
                        "WMRC Group" to item.wmrcGroup,
                        "WMRC Group Name" to item.wmrcGroupContactName,
                        "Status" to item.refStatusCd,
                        "Date" to item.yearMonth,
                        "Incident Count" to item.incidentCount,
                    )
                }
            } catch (e:Exception){
                AppToast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                println(e.message)
            } finally {
                showExcelLoader.value = false
            }
        }
    }

}

data class IncidentCountWmrcGroupState(

    val dataState: DataState = DataState.Idle,
    val incidentCountWmrcGroupData: List<IncidentCountWmrcGroupData> = emptyList(),

    )
