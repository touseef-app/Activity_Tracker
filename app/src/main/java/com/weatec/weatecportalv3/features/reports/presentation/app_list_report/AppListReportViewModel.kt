package com.weatec.weatecportalv3.features.reports.presentation.app_list_report

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetAppListReportUseCase
import com.weatec.weatecportalv3.features.reports.navigation.AppListReport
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
class AppListReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAppListReportUseCase: GetAppListReportUseCase,
    private val exportCsvUseCase: ExportCsvUseCase,
) : ViewModel() {
    private val appListReportRoute: AppListReport = savedStateHandle.toRoute<AppListReport>()
    val getReportRequest =
        Json.decodeFromString(DetailedReportRequest.serializer(), appListReportRoute.requestData)

    val showLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1
    private var cachedCsvFile: File? = null
    private val csvMutex = Mutex()

    private var _appListReportState = MutableStateFlow(AppListReportState())
    val appListReportState = _appListReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getAppListReport(getReportRequest.copy(page = currentPage, perPage = AppConstants.PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getAppListReport(getReportRequest.copy(page = currentPage + 1, perPage = AppConstants.PER_PAGE))
        }
    }

    private fun getAppListReport(request: DetailedReportRequest) {
        viewModelScope.launch {
            setAppListReportState(DataState.Loading, emptyList())
            getAppListReportUseCase.invoke(request.copy(export = "N", pagination = "true"))
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setAppListReportState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setAppListReportState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setAppListReportState(state: DataState, data: List<App>) {
        dataStateMutex.withLock {
            _appListReportState.update {
                it.copy(dataState = state, apps = it.apps + data)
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
                    _appListReportState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                    title = "App List Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    tableHeaders = listOf(
                        "Id",
                        "App Name",
                        "Platform",
                        "Package",
                        "First seen on",
                        "Group name",
                        "Reviewer notes",
                        "Date Modified",
                        "Device Type",
                        "Device Category",
                        "Device score level",
                        "Phone type",
                        "Phone score level",
                    )
                )
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _appListReportState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
                }
            }
            finally {
                showPdfLoader.value = false
            }
        }
    }


}

data class AppListReportState(

    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val apps: List<App> = emptyList(),
    )
