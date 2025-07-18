package com.example.weatec.features.reports.presentation.incident_analysis_report

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.domain.usecase.GetAllAppGroupsUseCase
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.domain.usecase.GetAllContactsUseCase
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.ReportFilter
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.domain.usecase.GetReportTypesUseCase
import com.example.weatec.features.reports.domain.usecase.GetReportsUseCase
import com.example.weatec.features.reports.navigation.IncidentAnalysis
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.example.weatec.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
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
class IncidentAnalysisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getReportsUseCase: GetReportsUseCase,
) : ViewModel() {
    private val incidentAnalysis: IncidentAnalysis = savedStateHandle.toRoute<IncidentAnalysis>()
    val getReportRequest = Json.decodeFromString(GetReportRequest.serializer(), incidentAnalysis.requestData)

    val showLoader = mutableStateOf(false)

    private var _incidentAnalysisState = MutableStateFlow(IncidentAnalysisState())
    val incidentAnalysisState = _incidentAnalysisState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getIncidentAnalysisReport(getReportRequest)
    }

    private fun getIncidentAnalysisReport(request: GetReportRequest) {
        viewModelScope.launch {
            setIncidentAnalysisState(DataState.Loading, emptyList())
            getReportsUseCase.invoke(request)
                .onSuccess { result ->
                    setIncidentAnalysisState(DataState.Success, result)
                }.onFailure { error ->
                    setIncidentAnalysisState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setIncidentAnalysisState(state: DataState, data: List<ReportData>) {
        dataStateMutex.withLock {
            _incidentAnalysisState.update {
                it.copy(incidentAnalysisState = state, incidentAnalysisData = data)
            }
        }
    }

}

data class IncidentAnalysisState(

    val incidentAnalysisState: DataState = DataState.Idle,
    val incidentAnalysisData: List<ReportData> = emptyList(),

    )
