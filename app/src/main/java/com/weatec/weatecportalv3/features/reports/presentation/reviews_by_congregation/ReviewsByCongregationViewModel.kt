package com.weatec.weatecportalv3.features.reports.presentation.reviews_by_congregation

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.exportExcelFile
import com.weatec.weatecportalv3.core.utils.exportPdfFile
import com.weatec.weatecportalv3.core.utils.toSnakeCase
import com.weatec.weatecportalv3.features.reports.data.ReviewedIncident
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetReviewsByCongregationUseCase
import com.weatec.weatecportalv3.features.reports.navigation.ReviewsByCongregation
import com.weatec.weatecportalv3.core.utils.AppConstants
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
class ReviewsByCongregationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getReviewsByCongregationUseCase: GetReviewsByCongregationUseCase,
) : ViewModel() {
    private val reviewsByCongregation: ReviewsByCongregation = savedStateHandle.toRoute<ReviewsByCongregation>()
    val getReportRequest = Json.decodeFromString(DetailedReportRequest.serializer(), reviewsByCongregation.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _reviewsByCongregationState = MutableStateFlow(ReviewsByCongregationState())
    val reviewsByCongregationState = _reviewsByCongregationState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getReviewsByCongregation(getReportRequest.copy(page = currentPage, perPage = AppConstants.PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getReviewsByCongregation(getReportRequest.copy(page = currentPage + 1, perPage = AppConstants.PER_PAGE))
        }
    }

    private fun getReviewsByCongregation(request: DetailedReportRequest) {
        viewModelScope.launch {
            setReviewByCongregationState(DataState.Loading, emptyList())
            getReviewsByCongregationUseCase.invoke(request)
                .onSuccess { result ->
                    setReviewByCongregationState(DataState.Success, result.data ?: emptyList())
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                }.onFailure { error ->
                    setReviewByCongregationState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setReviewByCongregationState(state: DataState, data: List<ReviewedIncident>) {
        dataStateMutex.withLock {
            _reviewsByCongregationState.update {
                it.copy( dataState = state, reviewsByCongregationData = it.reviewsByCongregationData + data )
            }
        }
    }

    fun exportPdf(context: Context) {
        if (_reviewsByCongregationState.value.reviewsByCongregationData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true
                try {
                    exportPdfFile(
                        context,
                        _reviewsByCongregationState.value.reviewsByCongregationData,
                        fileName = getReportRequest.code?.toSnakeCase() ?: "report",
                        title = context.getString(
                            if (getReportRequest.code == "localReviewsByCongregation")
                                R.string.local_review_by_congregation
                            else R.string.initial_review_by_congregation
                        ),
                        dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        headers = listOf(
                            "Incident Name",
                            "Incident Description",
                            "Reviewed By",
                            "Created In"
                        ),
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Incident Name" to item.name,
                            "Incident Description" to item.description,
                            "Reviewed By" to item.reviewedByName,
                            "Created In" to item.groupName,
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
        if (_reviewsByCongregationState.value.reviewsByCongregationData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
                        data = _reviewsByCongregationState.value.reviewsByCongregationData,
                        headers = listOf(
                            "Incident Name",
                            "Incident Description",
                            "Reviewed By",
                            "Created In"
                        ),
                        fileName = if (getReportRequest.code == "initialReviewsByCongregation") "initial_review_by_congregation" else "local_review_by_congregation",
                        sheetName = "Review By Congregation",
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Incident Name" to item.name,
                            "Incident Description" to item.description,
                            "Reviewed By" to item.reviewedByName,
                            "Created In" to item.groupName,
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

data class ReviewsByCongregationState(

    val dataState: DataState = DataState.Idle,
    val reviewsByCongregationData: List<ReviewedIncident> = emptyList(),

    )
