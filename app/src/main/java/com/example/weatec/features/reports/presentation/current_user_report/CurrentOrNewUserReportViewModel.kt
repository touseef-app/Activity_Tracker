package com.example.weatec.features.reports.presentation.current_user_report

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.example.weatec.core.utils.exportPdfFile
import com.example.weatec.features.reports.data.CurrentUserReportData
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.domain.usecase.GetCurrentUserReportUseCase
import com.example.weatec.features.reports.navigation.CurrentOrNewUserReport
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
class CurrentOrNewUserReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCurrentUserReportUseCase: GetCurrentUserReportUseCase,
) : ViewModel() {
    private val currentUserReport: CurrentOrNewUserReport = savedStateHandle.toRoute<CurrentOrNewUserReport>()
    val getReportRequest = Json.decodeFromString(DetailedReportRequest.serializer(), currentUserReport.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(true)
    val isNewUserReport = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _currentUserReportState = MutableStateFlow(CurrentOrNewUserReportState())
    val currentUserReportState = _currentUserReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        if(getReportRequest.code == "newUserReport"){
            isNewUserReport.value = true
        }
        getCurrentOrNewUserReport(getReportRequest.copy(page = currentPage, perPage = PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getCurrentOrNewUserReport(getReportRequest.copy(page = currentPage + 1, perPage = PER_PAGE))
        }
    }

    private fun getCurrentOrNewUserReport(request: DetailedReportRequest) {
        viewModelScope.launch {
            setCurrentOrNewUserReportState(DataState.Loading, emptyList())
            getCurrentUserReportUseCase.invoke(request)
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setCurrentOrNewUserReportState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setCurrentOrNewUserReportState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setCurrentOrNewUserReportState(state: DataState, data: List<CurrentUserReportData>) {
        dataStateMutex.withLock {
            _currentUserReportState.update {
                it.copy(dataState = state, currentOrNewUserReportData = it.currentOrNewUserReportData + data)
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

data class CurrentOrNewUserReportState(

    val dataState: DataState = DataState.Idle,
    val currentOrNewUserReportData: List<CurrentUserReportData> = emptyList(),

    )
