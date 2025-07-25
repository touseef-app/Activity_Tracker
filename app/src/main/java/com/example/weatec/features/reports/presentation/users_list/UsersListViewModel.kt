package com.example.weatec.features.reports.presentation.users_list

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.UserWithDevices
import com.example.weatec.features.reports.data.api.WmrcTimeData
import com.example.weatec.features.reports.domain.usecase.GetUsersWithDevicesUseCase
import com.example.weatec.features.reports.domain.usecase.GetWmrcResponseTimeUseCase
import com.example.weatec.features.reports.navigation.UserListReport
import com.example.weatec.features.reports.navigation.WmrcResponseTime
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
class UsersListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getUsersWithDevicesUseCase: GetUsersWithDevicesUseCase
) : ViewModel() {
    private val userListReport: UserListReport = savedStateHandle.toRoute<UserListReport>()
    val getReportRequest = Json.decodeFromString(GetReportRequest.serializer(), userListReport.requestData)

    val showLoader = mutableStateOf(false)

    private var _usersState = MutableStateFlow(UsersState())
    val usersState = _usersState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getWmrcResponseTimeReport(getReportRequest)
    }

    private fun getWmrcResponseTimeReport(request: GetReportRequest) {
        viewModelScope.launch {
            setUsersState(DataState.Loading, emptyList())
            getUsersWithDevicesUseCase.invoke(request)
                .onSuccess { result ->
                    setUsersState(DataState.Success, result)
                    setDevicesCountState(result)
                }.onFailure { error ->
                    setUsersState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setUsersState(state: DataState, data: List<UserWithDevices>) {
        dataStateMutex.withLock {
            _usersState.update {
                it.copy(dataState = state, usersData = data)
            }
        }
    }

    private suspend fun setDevicesCountState(data: List<UserWithDevices>) {
        val totalDeviceCount = data.sumOf { it.devices?.size ?: 0 }
        val averageDevicesPerUser: Double = if (data.isNotEmpty()) {
            totalDeviceCount.toDouble() / data.size
        } else {
            0.0
        }
        dataStateMutex.withLock {
            _usersState.update {
                it.copy(totalDevicesCount = totalDeviceCount, averageDevicesPerUser = averageDevicesPerUser)
            }
        }
    }

}

data class UsersState(

    val dataState: DataState = DataState.Idle,
    val usersData: List<UserWithDevices> = emptyList(),
    val totalDevicesCount: Int? = null,
    val averageDevicesPerUser: Double? = null,

    )
