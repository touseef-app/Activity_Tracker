package com.weatec.weatecportalv3.features.reports.presentation.current_user_report

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.reports.data.CurrentUserReportData
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetCurrentUserReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.CurrentOrNewUserReport
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.createPdfFromCsvStream
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportCsvUseCase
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
class CurrentOrNewUserReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCurrentUserReportUseCase: GetCurrentUserReportUseCase,
    private val exportCsvUseCase: ExportCsvUseCase,
) : ViewModel() {
    private val currentUserReport: CurrentOrNewUserReport = savedStateHandle.toRoute<CurrentOrNewUserReport>()
    val getReportRequest = Json.decodeFromString(DetailedReportRequest.serializer(), currentUserReport.requestData)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(true)
    val isNewUserReport = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    private var cachedCsvFile: File? = null
    private val csvMutex = Mutex()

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
            getCurrentUserReportUseCase.invoke(request.copy(export = "N", pagination = "true"))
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


    private suspend fun getCsvTempFile(context: Context): File {
        return csvMutex.withLock {
            cachedCsvFile?.let { cached ->
                return@withLock cached
            }

            val response = exportCsvUseCase.invoke(
                request = getReportRequest.copy(export = "Y", pagination = "false")
            ).getOrThrow()

            val tempFile = File.createTempFile("export", ".csv", context.cacheDir)

            tempFile.outputStream().use { fileOut ->
                response.byteStream().use { apiStream ->
                    apiStream.copyTo(fileOut)
                }
            }

            cachedCsvFile = tempFile
            tempFile  // last expression in lambda is returned
        }
    }

    fun saveExportedCsv(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showExcelLoader.value = true

            try {
                val tempFile = getCsvTempFile(context)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    tempFile.inputStream().copyTo(out)  // just copy
                }
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _currentUserReportState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
                }
            } finally {
                showExcelLoader.value = false
            }
        }
    }

    fun saveExportedCsvAsPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                val tempFile = getCsvTempFile(context)
                createPdfFromCsvStream(
                    context,
                    tempFile.inputStream(),
                    uri,
                    title = if (getReportRequest.code == "districtGroupUserReport") "Current User Report" else "New User Report",
                    dateRange = "",
                    tableHeaders = listOf(
                        "Full Name",
                        "Company",
                        "Email",
                        "Phone",
                        "Congregation",
                        "Device Count",
                    )
                )
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _currentUserReportState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
                }
            }
            finally {
                showPdfLoader.value = false
            }
        }
    }
    /*
    fun exportPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true
            try {
                exportPdfFileToUri(
                    context,
                    uri = uri,
                    _currentUserReportState.value.currentOrNewUserReportData,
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
                exportExcelFileToUri(
                    context = context,
                    uri = uri,
                    data = _currentUserReportState.value.currentOrNewUserReportData,
                    headers = listOf(
                        "Full Name",
                        "Company",
                        "Email",
                        "Phone",
                        "Congregation",
                        "Device Count",
                    ),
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
                AppToast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                println(e.message)
            } finally {
                showExcelLoader.value = false
            }
        }
    }
    */

}

data class CurrentOrNewUserReportState(

    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val currentOrNewUserReportData: List<CurrentUserReportData> = emptyList(),

    )
