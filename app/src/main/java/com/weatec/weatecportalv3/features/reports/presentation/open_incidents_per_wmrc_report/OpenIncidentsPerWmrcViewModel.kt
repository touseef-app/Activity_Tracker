package com.weatec.weatecportalv3.features.reports.presentation.open_incidents_per_wmrc_report

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.createPdfFromCsvStream
import com.weatec.weatecportalv3.core.utils.exportPdfFromCsvStream
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.OpenIncidentsWmrctData
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportCsvUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetOpenIncidentsPerWmrcUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.navigation.OpenIncPerWmrcReport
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
class OpenIncidentsPerWmrcViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getOpenIncidentsPerWmrcUseCase: GetOpenIncidentsPerWmrcUseCase,
    private val exportCsvUseCase: ExportCsvUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    private val wmrcResponseTime: OpenIncPerWmrcReport = savedStateHandle.toRoute<OpenIncPerWmrcReport>()
    val getReportRequest = Json.decodeFromString(BasicReportRequest.serializer(), wmrcResponseTime.requestData)
    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)

    val showLoader = mutableStateOf(false)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

    private var cachedCsvFile: File? = null
    private val csvMutex = Mutex()
    private var _openIncidentsState = MutableStateFlow(OpenIncidentsReportState())
    val openIncidentsState = _openIncidentsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getOpenIncidentsReport(getReportRequest.copy(page = currentPage, perPage = AppConstants.PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getOpenIncidentsReport(getReportRequest.copy(page = currentPage + 1, perPage = AppConstants.PER_PAGE))
        }
    }

    private fun getOpenIncidentsReport(request: BasicReportRequest) {
        viewModelScope.launch {
            setOpenIncidentsReportState(DataState.Loading, emptyList())
            getOpenIncidentsPerWmrcUseCase.invoke(request)
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setOpenIncidentsReportState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setOpenIncidentsReportState(DataState.Error(error.message ?: "No record found"), emptyList())
                }
        }
    }

    private suspend fun setOpenIncidentsReportState(state: DataState, data: List<OpenIncidentsWmrctData>) {
        dataStateMutex.withLock {
            _openIncidentsState.update {
                it.copy(dataState = state, openIncidentsData = it.openIncidentsData + data)
            }
        }
    }

    private suspend fun getCsvTempFile(context: Context): File {
        return csvMutex.withLock {
            cachedCsvFile?.let { cached ->
                return@withLock cached
            }

            val response = exportCsvUseCase.invoke(
                request = DetailedReportRequest(
                    code = getReportRequest.code,
                    startDate = getReportRequest.startDate,
                    endDate = getReportRequest.endDate,
                    export = "Y",
                    pagination = "false" )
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

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _openIncidentsState.update {
                it.copy(sendEmailState = state)
            }
        }
    }


    fun generatePdf(context: Context) {
        if (cachedPdf != null){
            showEmailDialog.value = true
        } else{
            viewModelScope.launch(Dispatchers.IO) {
                setSendEmailState(DataState.Loading)
                try {
                    val cachedCsv = getCsvTempFile(context)


                    if (cachedPdf == null){

                        cachedPdf = createPdfFromCsvStream(
                            context,
                            cachedCsv.inputStream(),
                            title = "Open incidents Per WMRC Report",
                            dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                            tableHeaders = listOf(
                                "WMRC User Id",
                                "WMRC User Name",
                                "Open Incidents",
                            ),
                            fileName = "open_incidents_per_wmrc_report"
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
                    _openIncidentsState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                exportPdfFromCsvStream(
                    context,
                    tempFile.inputStream(),
                    uri,
                    title = "Open incidents Per WMRC Report",
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    tableHeaders = listOf(
                        "WMRC User Id",
                        "WMRC User Name",
                        "Open Incidents",
                    )
                )
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _openIncidentsState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
                }
            }
            finally {
                showPdfLoader.value = false
            }
        }
    }

}

data class OpenIncidentsReportState(

    val sendEmailState: DataState = DataState.Idle,
    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val openIncidentsData: List<OpenIncidentsWmrctData> = emptyList(),

    )
