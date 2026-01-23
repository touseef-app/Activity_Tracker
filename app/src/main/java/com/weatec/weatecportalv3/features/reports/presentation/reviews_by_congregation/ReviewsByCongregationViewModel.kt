package com.weatec.weatecportalv3.features.reports.presentation.reviews_by_congregation

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.reports.data.ReviewedIncident
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetReviewsByCongregationUseCase
import com.weatec.weatecportalv3.features.reports.navigation.ReviewsByCongregation
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.createPdfFromCsvStream
import com.weatec.weatecportalv3.core.utils.exportPdfFromCsvStream
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportCsvUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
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
import kotlin.collections.listOf

@HiltViewModel
class ReviewsByCongregationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getReviewsByCongregationUseCase: GetReviewsByCongregationUseCase,
    private val exportCsvUseCase: ExportCsvUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {
    private val reviewsByCongregation: ReviewsByCongregation = savedStateHandle.toRoute<ReviewsByCongregation>()
    val getReportRequest = Json.decodeFromString(DetailedReportRequest.serializer(), reviewsByCongregation.requestData)
    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)

    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    val showLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)


    private var cachedCsvFile: File? = null
    private val csvMutex = Mutex()

    private var _reviewsByCongregationState = MutableStateFlow(ReviewsByCongregationState())
    val reviewsByCongregationState = _reviewsByCongregationState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getReviewsByCongregation(getReportRequest.copy(page = currentPage, perPage = AppConstants.PER_PAGE))
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getReviewsByCongregation(getReportRequest.copy(page = currentPage + 1, perPage = AppConstants.PER_PAGE))
        }
    }

    private fun getReviewsByCongregation(request: DetailedReportRequest) {
        viewModelScope.launch {
            setReviewByCongregationState(DataState.Loading, emptyList())
            getReviewsByCongregationUseCase.invoke(request.copy(export = "N", pagination = "true"))
                .onSuccess { result ->
                    setReviewByCongregationState(DataState.Success, result.data ?: emptyList())
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                }.onFailure { error ->
                    setReviewByCongregationState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setReviewByCongregationState(state: DataState, data: List<ReviewedIncident>) {
        dataStateMutex.withLock {
            _reviewsByCongregationState.update {
                it.copy( dataState = state, reviewsByCongregationData = it.reviewsByCongregationData + data )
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

    private suspend fun setSendEmailState(state: DataState) {
        dataStateMutex.withLock {
            _reviewsByCongregationState.update {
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
                            title = context.getString(
                                if (getReportRequest.code == "localReviewsByCongregation")
                                    R.string.local_review_by_congregation
                                else R.string.initial_review_by_congregation
                            ),
                            dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                            tableHeaders = listOf(
                                "Date",
                                "User Name",
                                "Incident Name",
                                "Description",
                                "Score Change",
                                "Current Score",
                                "Current Status"
                            ),
                            fileName = if (getReportRequest.code == "localReviewsByCongregation") "local_reviews_by_congregation_report" else "initial_reviews_by_congregation_report"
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
                    _reviewsByCongregationState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                    title = context.getString(
                        if (getReportRequest.code == "localReviewsByCongregation")
                            R.string.local_review_by_congregation
                        else R.string.initial_review_by_congregation
                    ),
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    tableHeaders = listOf("Incident Name", "Description", "Reviewed By", "Created In"))
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _reviewsByCongregationState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                    _reviewsByCongregationState.value.reviewsByCongregationData,
                    title = context.getString(
                        if (getReportRequest.code == "localReviewsByCongregation")
                            R.string.local_review_by_congregation
                        else R.string.initial_review_by_congregation
                    ),
                    dateRange = "Date Range: ${getReportRequest.startDate} - ${getReportRequest.startDate}",
                    headers = listOf(
                        "Incident Name",
                        "Incident Description",
                        "Reviewed By",
                        "Created In"
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Incident Name" to item.name,
                        "Incident Description" to item.description,
                        "Reviewed By" to item.reviewedByName,
                        "Created In" to item.groupName,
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
                    data = _reviewsByCongregationState.value.reviewsByCongregationData,
                    headers = listOf(
                        "Incident Name",
                        "Incident Description",
                        "Reviewed By",
                        "Created In"
                    ),
                    sheetName = "Review By Congregation",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Incident Name" to item.name,
                        "Incident Description" to item.description,
                        "Reviewed By" to item.reviewedByName,
                        "Created In" to item.groupName,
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

data class ReviewsByCongregationState(

    val exportState: DataState = DataState.Idle,
    val dataState: DataState = DataState.Idle,
    val sendEmailState: DataState = DataState.Idle,
    val reviewsByCongregationData: List<ReviewedIncident> = emptyList(),

    )
