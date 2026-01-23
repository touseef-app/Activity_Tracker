package com.weatec.weatecportalv3.features.reports.presentation.users_list

import android.content.Context
import android.net.Uri
import android.widget.Toast

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.exportUsersWithDevicesExcelToUri
import com.weatec.weatecportalv3.core.utils.exportUsersWithDevicesPdfToUri
import com.weatec.weatecportalv3.core.utils.generatePdfFile
import com.weatec.weatecportalv3.core.utils.generatePdfForUsersWithDevices
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.UserWithDevices
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetUsersWithDevicesUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.navigation.UserListReport
import com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog.SendEmailDialogViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject

@HiltViewModel
class UsersListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getUsersWithDevicesUseCase: GetUsersWithDevicesUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    private val userListReport: UserListReport = savedStateHandle.toRoute<UserListReport>()
    val getReportRequest = Json.decodeFromString(DetailedReportRequest.serializer(), userListReport.requestData)

    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)
    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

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

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _usersState.update {
                it.copy(sendEmailState = state)
            }
        }
    }

    fun generatePdf(context: Context) {
        if (cachedPdf == null){
            viewModelScope.launch(Dispatchers.IO) {
                setSendEmailState(DataState.Loading)
                try {
                    cachedPdf = generatePdfForUsersWithDevices(
                        context,
                        data = _usersState.value.usersData,
                        title = "Incident Analysis Report",
                        dateRange = "Report Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                        deviceHeaders = listOf("Device Name", "Platform", "Type", "Notes"),
                    ) { device ->
                        mapOf(
                            "Device Name" to device.deviceName,
                            "Platform" to device.platform,
                            "Type" to device.source,
                            "Notes" to device.notes,
                        )
                    }
                    if (cachedPdf != null){
                        setSendEmailState(DataState.Success)
                        showEmailDialog.value = true
                    }else{
                        setSendEmailState(DataState.Error("Failed to generate pdf"))
                    }
                } catch (e:Exception){
                    setSendEmailState(DataState.Error(e.message.toString()))
                    println(e.message)
                }
            }
        } else{
            showEmailDialog.value = true
        }
    }

    fun exportPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                exportUsersWithDevicesPdfToUri(
                    context = context,
                    uri = uri,
                    data = _usersState.value.usersData,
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
                AppToast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                println(e.message)
            } finally {
                showPdfLoader.value = false
            }
        }
    }

    fun exportExcel(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showExcelLoader.value = true
            try {
                exportUsersWithDevicesExcelToUri(
                    context = context,
                    uri = uri,
                    data = _usersState.value.usersData,
                )
            } catch (e:Exception){
                AppToast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                println(e.message)
            } finally {
                showExcelLoader.value = false
            }
        }
    }

}

data class UsersState(

    val sendEmailState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val usersData: List<UserWithDevices> = emptyList(),
    val totalDevicesCount: Int? = null,
    val averageDevicesPerUser: Double? = null,

    )
