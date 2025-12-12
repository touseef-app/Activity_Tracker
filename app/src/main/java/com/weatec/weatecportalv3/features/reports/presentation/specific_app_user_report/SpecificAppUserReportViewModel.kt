package com.weatec.weatecportalv3.features.reports.presentation.specific_app_user_report

import android.content.Context
import android.net.Uri
import android.widget.Toast

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.exportExcelFileToUri
import com.weatec.weatecportalv3.core.utils.exportPdfFileToUri
import com.weatec.weatecportalv3.features.reports.data.SpecificAppUserReportData
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetSpecificAppUserReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.SpecificAppUserReport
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

    fun exportPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true
            try {
                exportPdfFileToUri(
                    context,
                    uri = uri,
                    _specificAppUserReportState.value.data?.users ?: emptyList(),
                    title = "Specific App User Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    headers = listOf(
                        "User Name",
                        "Email",
                        "Devices",
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "User Name" to item.name,
                        "Email" to item.email,
                        "Devices" to item.devices,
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
                    data = _specificAppUserReportState.value.data?.users ?: emptyList(),
                    headers = listOf(
                        "User Name",
                        "Email",
                        "Devices",
                    ),
                    sheetName = "Specific App User Report",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "User Name" to item.name,
                        "Email" to item.email,
                        "Devices" to item.devices,
                    )
                }
            } catch (e:Exception){
                println(e.message)
            } finally {
                showExcelLoader.value = false
            }
        }
    }

}

data class SpecificAppUserState(

    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val data: SpecificAppUserReportData? = null,

    )
