package com.weatec.weatecportalv3.features.reports.presentation.app_list_report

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
class AppListReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAppListReportUseCase: GetAppListReportUseCase,
//    private val getCsvWithDetailedRequestBodyUseCase: GetCsvWithDetailedRequestBodyUseCase,
) : ViewModel() {
    private val appListReportRoute: AppListReport = savedStateHandle.toRoute<AppListReport>()
    val getReportRequest =
        Json.decodeFromString(DetailedReportRequest.serializer(), appListReportRoute.requestData)

    val showLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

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

/*
    fun exportExcel(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showExcelLoader.value = true
            try {
                exportExcelFileToUri(
                    context = context,
                    uri = uri,
                    data = _appListReportState.value.exportedData,
                    headers = listOf(
                        "App Id",
                        "User Name",
                        "Created At",
                        "App Description",
                        "App Name",
                        "App Package Name",
                    ),
                    sheetName = "App List Report",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "App Id" to item.appId,
                        "User Name" to item.userName,
                        "Created At" to item.createdAt,
                        "App Description" to item.appDescription,
                        "App Name" to item.appName,
                        "App Package Name" to item.appPackageName,
                    )
                }

            } catch (e:Exception){
                Toast.makeText(context, "Failed to export", Toast.LENGTH_LONG).show()
                println(e.message)
            } finally {
                showExcelLoader.value = false
            }
        }
    }
    */

}

data class AppListReportState(

//    val exportState: DataState = DataState.Idle,
//    val exportedData: List<App> = emptyList(),
    val dataState: DataState = DataState.Idle,
    val apps: List<App> = emptyList(),
    )
