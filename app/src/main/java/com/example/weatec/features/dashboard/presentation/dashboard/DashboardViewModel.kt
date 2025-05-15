package com.example.weatec.features.dashboard.presentation.dashboard

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.domain.use_case.GetUsersForUnreviewedFilterUseCase
import com.example.weatec.features.dashboard.domain.use_case.GetIncidentStatusWiseUseCase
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
    private val getUsersForUnreviewedFilterUseCase: GetUsersForUnreviewedFilterUseCase,
): ViewModel() {

    private var _dashboardState = MutableStateFlow(DashboardState())
    val dashboardState = _dashboardState.asStateFlow()

    init {
        getIncidentStatusWise()
        getFilterUsers()
        Log.d("ViewModel", "DashboardViewModel init")

    }

    var userSearchQuery = mutableStateOf("")

    var incidentReportSelectedUser = mutableStateOf<User?>(null)
//    var incidentReportOption = mutableStateOf("")

    private val _incidentReportOptions = mutableStateOf<List<String>>(
        listOf("Option A","Option B", "Option C")
    )
    val incidentReportOptions: State<List<String>> = _incidentReportOptions

    private val _userComments = mutableStateOf<List<String>>(
       listOf(
           "asdd",
           "asddasd  d d",
           "asddadsd"
       )
    )
    val userComments: State<List<String>> = _userComments

    fun onSearchClick() {

    }

    fun onViewReportClick() {

    }

    private fun updateStatusWiseIncidentState(state: String, data: StatusWiseIncident?) {
        _dashboardState.update {
            it.copy(statusWiseIncidentState = state, statusWiseIncidents = data)
        }
    }
    private fun updateUnreviewedFilterUsersState(state: String, data: List<User>) {
        _dashboardState.update {
            it.copy(unreviewedFilterUsersState = state, unreviewedFilterUsersList = data)
        }
    }

    fun getIncidentStatusWise() {
        updateStatusWiseIncidentState(DataState.STATE_LOADING, null)
        viewModelScope.launch(Dispatchers.IO) {
            getIncidentStatusWiseUseCase.invoke()
                .onSuccess {
                    updateStatusWiseIncidentState(DataState.STATE_COMPLETED, it.first())
                }
                .onFailure {
                    updateStatusWiseIncidentState(DataState.STATE_ERROR, null)
                }
        }
    }


    fun getFilterUsers() {
        updateUnreviewedFilterUsersState(DataState.STATE_LOADING, emptyList())
        viewModelScope.launch(Dispatchers.IO) {
            getUsersForUnreviewedFilterUseCase.invoke(roleId = 7)
                .onSuccess {
                    Log.d("MainClass","getFilterUsers onSuccess ${it.size}")
                    updateUnreviewedFilterUsersState(DataState.STATE_COMPLETED, it)
                }
                .onFailure {
                    Log.d("MainClass","getFilterUsers onFailure $it, ${it.message}")
                    updateUnreviewedFilterUsersState(DataState.STATE_ERROR, emptyList())
                }
        }
    }

}

data class DashboardState(
    val statusWiseIncidentState: String = DataState.STATE_LOADING,
    val statusWiseIncidents: StatusWiseIncident? = null,

    val unreviewedFilterUsersState: String = DataState.STATE_LOADING,
    val unreviewedFilterUsersList: List<User> = emptyList(),
)