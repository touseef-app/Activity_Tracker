package com.example.weatec.features.reports.presentation.score_adjustment_analysis

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.domain.usecase.GetAllAppGroupsUseCase
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.domain.usecase.GetAllContactsUseCase
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.ReportFilter
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.domain.usecase.GetReportTypesUseCase
import com.example.weatec.features.reports.domain.usecase.GetReportsUseCase
import com.example.weatec.features.reports.domain.usecase.GetScoreAdjReportUseCase
import com.example.weatec.features.reports.navigation.IncidentAnalysis
import com.example.weatec.features.reports.navigation.ScoreAdjustmentAnalysis
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.users.data.api.GroupFilterData
import com.example.weatec.features.users.data.api.GroupFilterRequest
import com.example.weatec.features.users.domain.use_case.GetGroupFilterUseCase
import com.example.weatec.features.users.domain.use_case.GetUsersListUseCase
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
class ScoreAdjAnalysisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getScoreAdjReportUseCase: GetScoreAdjReportUseCase,
) : ViewModel() {
    private val scoreAdjAnalysisRoute: ScoreAdjustmentAnalysis = savedStateHandle.toRoute<ScoreAdjustmentAnalysis>()
    val getReportRequest = Json.decodeFromString(GetReportRequest.serializer(), scoreAdjAnalysisRoute.requestData)

    val showLoader = mutableStateOf(false)
    var currentPage: Int = 2
    var totalPages: Int = 1

    private var _scoreAjdReportState = MutableStateFlow(ScoreAjdReportState())
    val scoreAjdReportState = _scoreAjdReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getScoreAdjReport(getReportRequest.copy(page = currentPage, perPage = PER_PAGE))
    }

    fun loadNextPage() {
        Log.d("MainClass", "loadNextPage, currentPage=$currentPage, totalPages=$totalPages")
        if (currentPage < totalPages) {
            getScoreAdjReport(getReportRequest.copy(page = currentPage + 1, perPage = PER_PAGE))
        }
    }

    private fun getScoreAdjReport(request: GetReportRequest) {
        viewModelScope.launch {
            setScoreAdjAnalysisState(DataState.Loading, emptyList())
            getScoreAdjReportUseCase.invoke(request)
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setScoreAdjAnalysisState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setScoreAdjAnalysisState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setScoreAdjAnalysisState(state: DataState, data: List<Incident>) {
        dataStateMutex.withLock {
            _scoreAjdReportState.update {
                it.copy(dataState = state, scoreAdjReportData = it.scoreAdjReportData + data)
            }
        }
    }

}

data class ScoreAjdReportState(

    val dataState: DataState = DataState.Idle,
    val scoreAdjReportData: List<Incident> = emptyList(),

    )
