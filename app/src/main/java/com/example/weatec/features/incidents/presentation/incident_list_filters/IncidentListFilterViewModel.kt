package com.example.weatec.features.incidents.presentation.incident_list_filters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.util.CoilUtils.result
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.features.incidents.data.IncidentStatus
import com.example.weatec.features.incidents.domain.use_case.GetIncidentsStatusUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetFilterUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject


@HiltViewModel
class IncidentListFilterViewModel @Inject constructor(
    private val getUsersForFilterUseCase: GetFilterUsersUseCase,
//    private val getUserDevicesUseCase: GetUserDevicesUseCase,
//    private val getAllDevicesUseCase: GetAllDevicesUseCase,
    private val getIncidentsStatusUseCase: GetIncidentsStatusUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(IncidentFilterState())
    val filtersState = _filtersState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getUsersForFilters()
        getStatuses()
    }

    private fun getStatuses() {
        viewModelScope.launch {
            setStatusesState(DataState.Loading, emptyList())
            getIncidentsStatusUseCase.invoke().onSuccess {
                var arr = listOf(
                    IncidentStatus(refStatusCd = "Not Closed", description = "NOT CLOSED"),
                    IncidentStatus(refStatusCd = "ALL", description = "ALL")
                ) + it
                setStatusesState(DataState.Success, arr)
            }.onFailure {
                setStatusesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setStatusesState(state: DataState, data: List<IncidentStatus>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(statusesState = state, statusesList = data)
            }
        }
    }

    private suspend fun setFilterUsersState(state: DataState, data: List<User>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(usersState = state, usersList = data)
            }
        }
    }

    fun getUsersForFilters() {
        viewModelScope.launch(Dispatchers.IO) {
            setFilterUsersState(DataState.Loading, emptyList())
            getUsersForFilterUseCase.invoke().onSuccess { result ->
                var arr = listOf(User(name = "<No User Name>", userId = -1)) + result
                setFilterUsersState(DataState.Success, arr)
            }.onFailure {
                setFilterUsersState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
}

data class IncidentFilterState(

    val usersState: DataState = DataState.Loading,
    val usersList: List<User> = emptyList(),

    val statusesState: DataState = DataState.Loading,
    val statusesList: List<IncidentStatus> = emptyList(),
)