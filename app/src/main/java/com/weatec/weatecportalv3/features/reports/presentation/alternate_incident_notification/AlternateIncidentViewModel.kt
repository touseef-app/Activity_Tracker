package com.weatec.weatecportalv3.features.reports.presentation.alternate_incident_notification

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.exportExcelFile
import com.weatec.weatecportalv3.core.utils.exportPdfFile
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetAltIncidentContactsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class AlternateIncidentViewModel @Inject constructor(
    private val getAltIncidentContactsUseCase: GetAltIncidentContactsUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(true)
    val showPdfLoader = mutableStateOf(false)
    val showExcelLoader = mutableStateOf(false)

    private var _alternateIncidentReportState = MutableStateFlow(AlternateIncidentReportState())
    val alternateIncidentReportState = _alternateIncidentReportState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getAlternateIncidentContacts()
    }

    private fun getAlternateIncidentContacts() {
        viewModelScope.launch {
            setContactsState(DataState.Loading, emptyList())
            getAltIncidentContactsUseCase.invoke(order = null, pagination = false, export = "N")
                .onSuccess { result ->
                    setContactsState(DataState.Success, result)
                }.onFailure { error ->
                    setContactsState(
                        DataState.Error(error.message ?: "No record found"),
                        emptyList()
                    )
                }
        }
    }

    private suspend fun setContactsState(state: DataState, data: List<Contact>) {
        dataStateMutex.withLock {
            _alternateIncidentReportState.update {
                it.copy( contactsState = state, contactsData = data )
            }
        }
    }

    fun exportPdf(context: Context) {
        if (_alternateIncidentReportState.value.contactsData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showPdfLoader.value = true
                try {
                    exportPdfFile(
                        context,
                        _alternateIncidentReportState.value.contactsData,
                        fileName = "alternate_incident_notification_report",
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
        if (_alternateIncidentReportState.value.contactsData.isNotEmpty()){
            viewModelScope.launch(Dispatchers.IO) {
                showExcelLoader.value = true
                try {
                    exportExcelFile(
                        context = context,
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
                        fileName = "alternate_incident_notification_report",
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

data class AlternateIncidentReportState(

    val contactsState: DataState = DataState.Idle,
    val contactsData: List<Contact> = emptyList(),

    )
