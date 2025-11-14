package com.weatec.weatecportalv3.features.reports.presentation.comment_request_report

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
import com.weatec.weatecportalv3.features.reports.data.api.CommentRequestData
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetCommentRequestUseCase
import com.weatec.weatecportalv3.features.reports.navigation.CommentRequestReport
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
class CommentRequestViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCommentRequestUseCase: GetCommentRequestUseCase,
) : ViewModel() {
    private val wmrcResponseTime: CommentRequestReport = savedStateHandle.toRoute<CommentRequestReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

    private var _commentRequestState = MutableStateFlow(CommentRequestState())
    val commentRequestState = _commentRequestState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getWmrcResponseTimeReport(getReportRequest)
    }

    private fun getWmrcResponseTimeReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setWmrcResponseTimeState(DataState.Loading, emptyList())
            getCommentRequestUseCase.invoke(request)
                .onSuccess { result ->
                    setWmrcResponseTimeState(DataState.Success, result)
                }.onFailure { error ->
                    setWmrcResponseTimeState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setWmrcResponseTimeState(state: DataState, data: List<CommentRequestData>) {
        dataStateMutex.withLock {
            _commentRequestState.update {
                it.copy(dataState = state, commentRequestReportData = data)
            }
        }
    }

    fun exportPdf(context: Context) {
        if (_commentRequestState.value.commentRequestReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true

                try {
                    exportPdfFile(
                        context,
                        _commentRequestState.value.commentRequestReportData,
                        fileName = "wmrc_avg_response_time_report",
                        title = "WRC Avg Response Time Report",
                        dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf(
                            "User Id",
                            "WMRC Name",
                            "Comment Request Count",
                        ),
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "User Id" to item.userId,
                            "WMRC Name" to item.wmrcName,
                            "Comment Request Count" to item.commentRequestCount,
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
        if (_commentRequestState.value.commentRequestReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
                        data = _commentRequestState.value.commentRequestReportData,
                        headers = listOf(
                            "User Id",
                            "WMRC Name",
                            "Comment Request Count",
                        ),
                        fileName = "wmrc_avg_response_time",
                        sheetName = "Wmrc Avg Response Time",
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "User Id" to item.userId,
                            "WMRC Name" to item.wmrcName,
                            "Comment Request Count" to item.commentRequestCount,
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

data class CommentRequestState(

    val dataState: DataState = DataState.Idle,
    val commentRequestReportData: List<CommentRequestData> = emptyList(),

    )
