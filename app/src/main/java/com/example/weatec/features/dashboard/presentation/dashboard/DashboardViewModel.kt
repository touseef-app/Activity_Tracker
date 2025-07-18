package com.example.weatec.features.dashboard.presentation.dashboard

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.utils.AppConstants.DASH_BOARD_PER_PAGE_COMMENT
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.data.api.UnreviewedIncidentsReportResponse
import com.example.weatec.features.dashboard.domain.use_case.GetIncidentStatusWiseUseCase
import com.example.weatec.features.dashboard.domain.use_case.GetUnreviewedIncidentsReportUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentCommentsDashboardUseCase
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.users.domain.use_case.GetUsersListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getIncidentStatusWiseUseCase: GetIncidentStatusWiseUseCase,
    private val getUsersListUseCase: GetUsersListUseCase,
    private val getIncidentCommentsUseCase: GetIncidentCommentsDashboardUseCase,
    private val getUnreviewedIncidentsReportUseCase: GetUnreviewedIncidentsReportUseCase,
) : ViewModel() {

    private var _dashboardState = MutableStateFlow(DashboardState())
    val dashboardState = _dashboardState.asStateFlow()
    var userSearchQuery = mutableStateOf("")

    var incidentReportSelectedUser = mutableStateOf<User?>(null)

    init {
        if (PermissionsManager.canViewModule(Module.Dashboard.Statistics)) {
            getIncidentStatusWise()
        }
        if (PermissionsManager.canViewModule(Module.Dashboard.ViewWmrcIncidentReport)) {
            getFilterUsers()
        } else {
            incidentReportSelectedUser.value = User(
                userId = AppState.currentUser.value?.userId,
                name = AppState.currentUser.value?.name
            )
        }
        getIncidentComments()
    }


    fun onSearchClick() {

    }

//    fun onViewReportClick() {
//
//    }

    private fun updateStatusWiseIncidentState(state: DataState, data: StatusWiseIncident?) {
        _dashboardState.update {
            it.copy(statusWiseIncidentState = state, statusWiseIncidents = data)
        }
    }

    private fun updateUnreviewedFilterUsersState(state: DataState, data: List<User>) {
        _dashboardState.update {
            it.copy(unreviewedFilterUsersState = state, unreviewedFilterUsersList = data)
        }
    }

    private fun updateCommentsList(data: List<CommentData>) {
        _dashboardState.update { it.copy(commentsList = it.commentsList + data) }
    }

    private fun updateCommentsState(state: DataState) {
        _dashboardState.update { it.copy(commentsState = state) }
    }

    private fun getIncidentStatusWise() {
        updateStatusWiseIncidentState(DataState.Loading, null)
        viewModelScope.launch(Dispatchers.IO) {
            getIncidentStatusWiseUseCase.invoke()
                .onSuccess {
                    updateStatusWiseIncidentState(DataState.Success, it.first())
                }
                .onFailure {
                    updateStatusWiseIncidentState(DataState.Error(it.message ?: ""), null)
                }
        }
    }


    private fun getFilterUsers() {
        updateUnreviewedFilterUsersState(DataState.Loading, emptyList())
        viewModelScope.launch(Dispatchers.IO) {
            getUsersListUseCase.invoke(
                GetUsersRequest(roleId = 7, pagination = "false"))
                .onSuccess {
                    Log.d("MainClass", "getFilterUsers onSuccess ${it.size}")
                    updateUnreviewedFilterUsersState(DataState.Success, it)
                }
                .onFailure {
                    Log.d("MainClass", "getFilterUsers onFailure $it, ${it.message}")
                    updateUnreviewedFilterUsersState(DataState.Error(it.message ?: ""), emptyList())
                }
        }
    }

    private fun getIncidentComments() {
        updateCommentsState(DataState.Loading)
        viewModelScope.launch(Dispatchers.IO) {
            getIncidentCommentsUseCase.invoke(page = 1, perPage = DASH_BOARD_PER_PAGE_COMMENT)
                .onSuccess {
                    updateCommentsState(DataState.Success)
                    updateCommentsList(it.data ?: emptyList())
                    Log.d("MainClass", "getComments onSuccess ${it.data?.size}")
                }
                .onFailure {
                    updateCommentsState(DataState.Error(it.message ?: ""))
                    Log.d("MainClass", "getComments onFailure $it, ${it.message}")
                }
        }
    }

    fun getUnreviewedIncidentsReport() {
        updateIncidentsReportState(DataState.Loading, null)
        viewModelScope.launch(Dispatchers.IO) {
            getUnreviewedIncidentsReportUseCase.invoke(
                incidentReportSelectedUser.value?.userId ?: 0
            )
                .onSuccess { it ->
                    updateIncidentsReportState(DataState.Success, it)
                    Log.d(
                        "MainClass",
                        "getUnreviewedIncidentsReport onSuccess ${it.reportData?.last30DaysIncidents}"
                    )
                }
                .onFailure {
                    updateIncidentsReportState(DataState.Error(it.message ?: ""), null)
                    Log.d("MainClass", "getUnreviewedIncidentsReport onFailure $it, ${it.message}")
                }
        }
    }

    private fun updateIncidentsReportState(
        state: DataState,
        data: UnreviewedIncidentsReportResponse?
    ) {
        _dashboardState.update {
            it.copy(
                unreviewedIncidentsReportState = state,
                unreviewedIncidentsReport = data
            )
        }
    }

}

data class DashboardState(
    val statusWiseIncidentState: DataState = DataState.Loading,
    val statusWiseIncidents: StatusWiseIncident? = null,

    val unreviewedFilterUsersState: DataState = DataState.Idle,
    val unreviewedFilterUsersList: List<User> = emptyList(),

    val commentsState: DataState = DataState.Loading,
    val commentsList: List<CommentData> = emptyList(),

    val unreviewedIncidentsReportState: DataState = DataState.Idle,
    val unreviewedIncidentsReport: UnreviewedIncidentsReportResponse? = null,
)