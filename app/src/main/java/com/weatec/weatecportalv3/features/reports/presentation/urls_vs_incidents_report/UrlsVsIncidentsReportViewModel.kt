package com.weatec.weatecportalv3.features.reports.presentation.urls_vs_incidents_report

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.reports.data.ReportData
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetUrlsVsIncidentsReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.UrlsVsIncidentsReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class UrlsVsIncidentsReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getUrlsVsIncidentsReportUseCase: GetUrlsVsIncidentsReportUseCase
) : ViewModel() {
    private val urlsVsIncidentsRoute: UrlsVsIncidentsReport = savedStateHandle.toRoute<UrlsVsIncidentsReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), urlsVsIncidentsRoute.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)

    private var _urlsVsIncidentsState = MutableStateFlow(UrlsVsIncidentsState())
    val urlsVsIncidentsState = _urlsVsIncidentsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getUrlsVsIncidentsReport(getReportRequest)
    }

    private fun getUrlsVsIncidentsReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setUrlsVsIncidentsState(DataState.Loading, null)
            getUrlsVsIncidentsReportUseCase.invoke(request)
                .onSuccess { result ->
                    setUrlsVsIncidentsState(DataState.Success, result)
                }.onFailure { error ->
                    setUrlsVsIncidentsState(DataState.Error(error.message ?: "No record found"), null)
                }
        }
    }

    private suspend fun setUrlsVsIncidentsState(state: DataState, data: ReportData?) {
        dataStateMutex.withLock {
            _urlsVsIncidentsState.update {
                it.copy(dataState = state, data = data)
            }
        }
    }

}

data class UrlsVsIncidentsState(

    val dataState: DataState = DataState.Idle,
    val data: ReportData? = null,

    )
