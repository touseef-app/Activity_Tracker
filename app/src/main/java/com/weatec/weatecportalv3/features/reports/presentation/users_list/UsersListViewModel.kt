package com.weatec.weatecportalv3.features.reports.presentation.users_list

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.exportUsersWithDevicesExcel
import com.weatec.weatecportalv3.core.utils.exportUsersWithDevicesPdf
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.UserWithDevices
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetUsersWithDevicesUseCase
import com.weatec.weatecportalv3.features.reports.navigation.UserListReport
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
class UsersListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getUsersWithDevicesUseCase: GetUsersWithDevicesUseCase
) : ViewModel() {
    private val userListReport: UserListReport = savedStateHandle.toRoute<UserListReport>()
    val getReportRequest = Json.decodeFromString(DetailedReportRequest.serializer(), userListReport.requestData)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

    private var _usersState = MutableStateFlow(UsersState())
    val usersState = _usersState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getWmrcResponseTimeReport(getReportRequest)
    }

    private fun getWmrcResponseTimeReport(request: DetailedReportRequest) {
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

    fun exportPdf(context: Context) {
        if (_usersState.value.usersData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true

                try {
                    exportUsersWithDevicesPdf(
                        context = context,
                        data = _usersState.value.usersData,
                        fileName = "user_list_report",
                        dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.endDate}",
                        deviceHeaders = listOf("Device Name", "Platform", "Type", "Notes"),
                        deviceRowMapper = { device ->
                            mapOf(
                                "Device Name" to device.deviceName,
                                "Platform" to device.platform,
                                "Type" to device.source,
                                "Notes" to device.notes,
                            )
                        },
                    )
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
        if (_usersState.value.usersData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportUsersWithDevicesExcel(
                        context = context,
                        data = _usersState.value.usersData,
                        fileName = "user_list_report",
                    )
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

data class UsersState(

    val dataState: DataState = DataState.Idle,
    val usersData: List<UserWithDevices> = emptyList(),
    val totalDevicesCount: Int? = null,
    val averageDevicesPerUser: Double? = null,

    )
