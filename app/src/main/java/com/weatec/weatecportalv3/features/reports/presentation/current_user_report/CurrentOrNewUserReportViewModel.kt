package com.weatec.weatecportalv3.features.reports.presentation.current_user_report

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.exportExcelFile
import com.weatec.weatecportalv3.core.utils.exportPdfFile
import com.weatec.weatecportalv3.features.reports.data.CurrentUserReportData
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetCurrentUserReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.CurrentOrNewUserReport
import com.weatec.weatecportalv3.core.utils.AppConstants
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
class CurrentOrNewUserReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCurrentUserReportUseCase: GetCurrentUserReportUseCase,
) : ViewModel() {
    private val currentUserReport: CurrentOrNewUserReport = savedStateHandle.toRoute<CurrentOrNewUserReport>()
    val getReportRequest = Json.decodeFromString(DetailedReportRequest.serializer(), currentUserReport.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(true)
    val isNewUserReport = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _currentUserReportState = MutableStateFlow(CurrentOrNewUserReportState())
    val currentUserReportState = _currentUserReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        if(getReportRequest.code == "newUserReport"){
            isNewUserReport.value = true
        }
        getCurrentOrNewUserReport(getReportRequest.copy(page = currentPage, perPage = AppConstants.PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getCurrentOrNewUserReport(getReportRequest.copy(page = currentPage + 1, perPage = AppConstants.PER_PAGE))
        }
    }

    private fun getCurrentOrNewUserReport(request: DetailedReportRequest) {
        viewModelScope.launch {
            setCurrentOrNewUserReportState(DataState.Loading, emptyList())
            getCurrentUserReportUseCase.invoke(request)
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setCurrentOrNewUserReportState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setCurrentOrNewUserReportState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setCurrentOrNewUserReportState(state: DataState, data: List<CurrentUserReportData>) {
        dataStateMutex.withLock {
            _currentUserReportState.update {
                it.copy(dataState = state, currentOrNewUserReportData = it.currentOrNewUserReportData + data)
            }
        }
    }

    fun exportPdf(context: Context) {
        if (_currentUserReportState.value.currentOrNewUserReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true
                try {
                    exportPdfFile(
                        context,
                        _currentUserReportState.value.currentOrNewUserReportData,
                        fileName = if (getReportRequest.code == "districtGroupUserReport") "current_user_report" else "new_user_report",
                        title = if (getReportRequest.code == "districtGroupUserReport") "Current User Report" else "New User Report",
                        dateRange = "",
                        headers = listOf(
                            "Full Name",
                            "Company",
                            "Email",
                            "Phone",
                            "Congregation",
                            "Device Count",
                        ),
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Full Name" to item.name,
                            "Company" to item.companyName,
                            "Email" to item.email,
                            "Phone" to item.phone,
                            "Congregation" to item.userCongregation,
                            "Device Count" to item.deviceCount,
                        )
                    }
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
        if (_currentUserReportState.value.currentOrNewUserReportData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
                        data = _currentUserReportState.value.currentOrNewUserReportData,
                        headers = listOf(
                            "Full Name",
                            "Company",
                            "Email",
                            "Phone",
                            "Congregation",
                            "Device Count",
                        ),
                        fileName = if (getReportRequest.code == "districtGroupUserReport") "current_user_report" else "new_user_report",
                        sheetName = if (getReportRequest.code == "districtGroupUserReport") "Current User Report" else "New User Report",
                        includeHeaders = true
                    ) { item ->
                        mapOf(
                            "Full Name" to item.name,
                            "Company" to item.companyName,
                            "Email" to item.email,
                            "Phone" to item.phone,
                            "Congregation" to item.userCongregation,
                            "Device Count" to item.deviceCount,
                        )
                    }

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

data class CurrentOrNewUserReportState(

    val dataState: DataState = DataState.Idle,
    val currentOrNewUserReportData: List<CurrentUserReportData> = emptyList(),

    )
