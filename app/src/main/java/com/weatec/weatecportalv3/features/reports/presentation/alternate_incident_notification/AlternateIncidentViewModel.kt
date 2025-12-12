package com.weatec.weatecportalv3.features.reports.presentation.alternate_incident_notification

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.createPdfFromCsvStream
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportAltIncidentContactsUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetAltIncidentContactsPaginatedUseCase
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
) : ViewModel() {

    val showLoader = mutableStateOf(true)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)
    var currentPage: Int = 1
    var totalPages: Int = 1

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
                createPdfFromCsvStream(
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

/*
    fun exportPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true
            try {
                exportPdfFileToUri(
                    context,
                    uri = uri,
                    _alternateIncidentReportState.value.contactsData,
                    title = "Alternate Incident Report",
                    dateRange = "",
                    headers = listOf(
                        "Full Name",
                        "Address",
                        "City",
                        "Email",
                        "Secondary Email",
                        "Phone",
                        "Cell",
                        "Alt Notification",
                    ),
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Full Name" to item.name,
                        "Address" to item.address,
                        "City" to item.city,
                        "Email" to item.email,
                        "Secondary Email" to item.alternateEmail,
                        "Phone" to item.phone,
                        "Cell" to item.cell,
                        "Alt Notification" to item.smsAlertYN,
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
                    data = _alternateIncidentReportState.value.contactsData,
                    headers = listOf(
                        "Full Name",
                        "Address",
                        "City",
                        "Email",
                        "Secondary Email",
                        "Phone",
                        "Cell",
                        "Alt Notification",
                    ),
                    sheetName = "Alternate Incident Notification Report",
                    includeHeaders = true
                ) { item ->
                    mapOf(
                        "Full Name" to item.name,
                        "Address" to item.address,
                        "City" to item.city,
                        "Email" to item.email,
                        "Secondary Email" to item.alternateEmail,
                        "Phone" to item.phone,
                        "Cell" to item.cell,
                        "Alt Notification" to item.smsAlertYN,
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

data class AlternateIncidentReportState(

    val exportState: DataState = DataState.Idle,
    val contactsState: DataState = DataState.Idle,
    val contactsData: List<Contact> = emptyList(),

    )
