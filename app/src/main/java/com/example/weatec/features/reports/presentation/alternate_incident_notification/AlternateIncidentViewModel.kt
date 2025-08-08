package com.example.weatec.features.reports.presentation.alternate_incident_notification

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.exportPdfFile
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.reports.domain.usecase.GetAltIncidentContactsUseCase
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

    fun <T> exportPdf(
        context: Context,
        data: List<T>,
        fileName: String,
        title: String = "Exported Data",
        dateRange: String,
        headers: List<String>? = null,
        includeHeaders: Boolean = true,
        rowMapper: (T) -> Map<String, Any?>
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            showPdfLoader.value = true

            try {
                exportPdfFile(
                    context = context,
                    data = data,
                    fileName = fileName,
                    title = title,
                    dateRange = dateRange,
                    headers = headers,
                    includeHeaders = includeHeaders,
                    rowMapper = rowMapper
                )
            } finally {
                showPdfLoader.value = false
            }
        }
    }

}

data class AlternateIncidentReportState(

    val contactsState: DataState = DataState.Idle,
    val contactsData: List<Contact> = emptyList(),

    )
