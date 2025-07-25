package com.example.weatec.features.reports.presentation.alternate_incident_notification

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.reports.data.SystemReportData
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.domain.usecase.GetAltIncidentContactsUseCase
import com.example.weatec.features.reports.domain.usecase.GetSystemReportUseCase
import com.example.weatec.features.reports.navigation.SystemReport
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
class AlternateIncidentViewModel @Inject constructor(
    private val getAltIncidentContactsUseCase: GetAltIncidentContactsUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(true)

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

}

data class AlternateIncidentReportState(

    val contactsState: DataState = DataState.Idle,
    val contactsData: List<Contact> = emptyList(),

    )
