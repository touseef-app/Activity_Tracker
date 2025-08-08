package com.example.weatec.features.reports.presentation.reviews_by_congregation

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.example.weatec.core.utils.exportPdfFile
import com.example.weatec.features.reports.data.ReviewedIncident
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.domain.usecase.GetReviewsByCongregationUseCase
import com.example.weatec.features.reports.navigation.ReviewsByCongregation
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
    val showLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _reviewsByCongregationState = MutableStateFlow(ReviewsByCongregationState())
    val reviewsByCongregationState = _reviewsByCongregationState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getReviewsByCongregation(getReportRequest.copy(page = currentPage, perPage = PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getReviewsByCongregation(getReportRequest.copy(page = currentPage + 1, perPage = PER_PAGE))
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

data class ReviewsByCongregationState(

    val dataState: DataState = DataState.Idle,
    val reviewsByCongregationData: List<ReviewedIncident> = emptyList(),

    )
