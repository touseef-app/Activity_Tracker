package com.weatec.weatecportalv3.features.dashboard.presentation.dashboard

import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.features.incidents.data.UserType
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.dashboard.data.api.StatusWiseIncident
import com.weatec.weatecportalv3.features.dashboard.data.api.UnreviewedIncidentsReportResponse
import com.weatec.weatecportalv3.features.dashboard.domain.use_case.GetIncidentStatusWiseUseCase
import com.weatec.weatecportalv3.features.dashboard.domain.use_case.GetUnreviewedIncidentsReportUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentCommentsDashboardUseCase
import com.weatec.weatecportalv3.features.users.data.api.GetUsersRequest
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUsersListUseCase
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetFilteredIncidentsUseCase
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
//    private val getIncidentCommentsUseCase: GetIncidentCommentsDashboardUseCase,
    private val getUnreviewedIncidentsReportUseCase: GetUnreviewedIncidentsReportUseCase,
    private val getFilteredIncidentsUseCase: GetFilteredIncidentsUseCase,
) : ViewModel() {

    private var _dashboardState = MutableStateFlow(DashboardState())
    val dashboardState = _dashboardState.asStateFlow()
    var userSearchQuery = mutableStateOf("")

    var incidentReportSelectedUser = mutableStateOf<User?>(null)

    init {
        if (AppState.currentUser.value?.role == UserType.USER.label) {
            getIncidents()
        } else {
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
        }
//        getIncidentComments()
    }

    fun getIncidents() {
        viewModelScope.launch {
            updateIncidentState(DataState.Loading, emptyList())
            getFilteredIncidentsUseCase.invoke(
                GetIncidentsRequest(
                    status = "NOT CLOSED",
                    userId = AppState.currentUser.value?.userId,
                    offset = 0,
                    perPage = 5
                )
            ).onSuccess { result ->
                updateIncidentState(DataState.Success, result.data ?: emptyList())
            }.onFailure { error ->
                updateIncidentState(DataState.Error(error.message.toString()), emptyList())
            }
        }
    }

    private fun updateIncidentState(state: DataState, data: List<Incident>) {
        _dashboardState.update {
            it.copy(incidentsState = state, incidentsList = data)
        }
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

//    private fun updateCommentsList(data: List<CommentData>) {
//        _dashboardState.update { it.copy(commentsList = it.commentsList + data) }
//    }
//
//    private fun updateCommentsState(state: DataState) {
//        _dashboardState.update { it.copy(commentsState = state) }
//    }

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
                GetUsersRequest(roleId = 7, pagination = "false")
            )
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

//    private fun getIncidentComments() {
//        updateCommentsState(DataState.Loading)
//        viewModelScope.launch(Dispatchers.IO) {
//            getIncidentCommentsUseCase.invoke(page = 1, perPage = AppConstants.DASH_BOARD_PER_PAGE_COMMENT)
//                .onSuccess {
//                    updateCommentsState(DataState.Success)
//                    updateCommentsList(it.data ?: emptyList())
//                }
//                .onFailure {
//                    updateCommentsState(DataState.Error(it.message ?: ""))
//                }
//        }
//    }

    fun getUnreviewedIncidentsReport() {
        updateIncidentsReportState(DataState.Loading, null)
        viewModelScope.launch(Dispatchers.IO) {
            getUnreviewedIncidentsReportUseCase.invoke(
                incidentReportSelectedUser.value?.userId ?: 0
            )
                .onSuccess { it ->
                    updateIncidentsReportState(DataState.Success, it)
                }
                .onFailure {
                    updateIncidentsReportState(DataState.Error(it.message ?: ""), null)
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

    val unreviewedIncidentsReportState: DataState = DataState.Idle,
    val unreviewedIncidentsReport: UnreviewedIncidentsReportResponse? = null,

    val incidentsState: DataState = DataState.Loading,
    val incidentsList: List<Incident> = emptyList(),
)