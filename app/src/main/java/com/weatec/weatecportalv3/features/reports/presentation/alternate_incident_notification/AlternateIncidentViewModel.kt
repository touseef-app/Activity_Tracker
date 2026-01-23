package com.weatec.weatecportalv3.features.reports.presentation.alternate_incident_notification

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.createPdfFromCsvStream
import com.weatec.weatecportalv3.core.utils.exportPdfFromCsvStream
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportAltIncidentContactsUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetAltIncidentContactsPaginatedUseCase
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
import java.io.File
import javax.inject.Inject

@HiltViewModel
class AlternateIncidentViewModel @Inject constructor(
    private val getAltIncidentContactsPaginatedUseCase: GetAltIncidentContactsPaginatedUseCase,
    private val exportAltIncidentContactsUseCase: ExportAltIncidentContactsUseCase,
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {

    val sendEmailDialogViewModel = SendEmailDialogViewModel(sendEmailUseCase)

    val showLoader = mutableStateOf(true)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

    var cachedPdf : File? = null
    val showEmailDialog = mutableStateOf(false)
    val showEmailLoader = mutableStateOf(false)

    private var cachedCsvFile: File? = null
    private val csvMutex = Mutex()

    private var _alternateIncidentReportState = MutableStateFlow(AlternateIncidentReportState())
    val alternateIncidentReportState = _alternateIncidentReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getAlternateIncidentContacts(page = currentPage)
    }
    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getAlternateIncidentContacts(page = currentPage + 1)
        }
    }

    private fun getAlternateIncidentContacts(page: Int) {
        viewModelScope.launch {
            setContactsState(DataState.Loading, emptyList())
            getAltIncidentContactsPaginatedUseCase.invoke(order = "desc", export = "N", page = page, perPage = AppConstants.PER_PAGE)
                .onSuccess { result ->
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                    setContactsState(DataState.Success, result.data ?: emptyList())
                }.onFailure { error ->
                    setContactsState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }
    private suspend fun getCsvTempFile(context: Context): File {
        return csvMutex.withLock {
            cachedCsvFile?.let { cached ->
                return@withLock cached
            }

            val response = exportAltIncidentContactsUseCase.invoke("desc").getOrThrow()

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
            _alternateIncidentReportState.update {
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
                            title = "Alternate Incident Notification Report",
                            dateRange = "Date Range: ",
                            tableHeaders = listOf(
                                "Full Name",
                                "Address",
                                "City",
                                "Email",
                                "Secondary Email",
                                "Phone",
                                "Cell",
                                "Alt Notification",
                            ),
                            fileName = "alternate_incident_notification_report"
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
                    _alternateIncidentReportState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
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
                    title = "Alternate Incident Report",
                    dateRange = "",
                    tableHeaders = listOf(
                        "Full Name",
                        "Address",
                        "City",
                        "Email",
                        "Secondary Email",
                        "Phone",
                        "Cell",
                        "Alt Notification",
                    )
                )
            } catch (e: Exception) {
                dataStateMutex.withLock {
                    _alternateIncidentReportState.update { it.copy( exportState = DataState.Error(e.message.toString()) ) }
                }
            }
            finally {
                showPdfLoader.value = false
            }
        }
    }


    private suspend fun setContactsState(state: DataState, data: List<Contact>) {
        dataStateMutex.withLock {
            _alternateIncidentReportState.update {
                it.copy( contactsState = state, contactsData = it.contactsData + data )
            }
        }
    }


}

data class AlternateIncidentReportState(

    val sendEmailState: DataState = DataState.Idle,
    val exportState: DataState = DataState.Idle,
    val contactsState: DataState = DataState.Idle,
    val contactsData: List<Contact> = emptyList(),

    )
