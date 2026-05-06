package com.weatec.weatecportalv3.features.incidents.presentation.close_multiple_incidents

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.data.api.CloseMultipleIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.domain.use_case.CloseMultipleIncidentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetFilteredIncidentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsFilteredWithEventsUseCase
import com.weatec.weatecportalv3.features.incidents.navigation.IncidentsFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CloseMultipleIncidentsViewModel @Inject constructor(
    private val getFilteredIncidentsUseCase: GetFilteredIncidentsUseCase,
    private val getIncidentsFilteredWithEventsUseCase: GetIncidentsFilteredWithEventsUseCase,
    private val closeMultipleIncidentsUseCase: CloseMultipleIncidentsUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(true)
    val closeMultipleIncidentsLoader = mutableStateOf(false)
    val canUpdate = mutableStateOf(false)
    val score = mutableStateOf("")
    val comment = mutableStateOf("")
    val status = mutableStateOf<IncidentStatus?>(null)

    var filterForStatus: String? = null // used when viewing incident from close multiple incidents page

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _closeIncidentUiEvent = MutableSharedFlow<DefaultUiEvent>()
    val closeIncidentUiEvent = _closeIncidentUiEvent.asSharedFlow()

    private val _selectedFilters = mutableStateOf<IncidentListFilters?>(null)
    val selectedFilters = _selectedFilters

    private var _incidents = mutableStateOf<List<Incident>>(emptyList())
    val incidents: MutableState<List<Incident>> = _incidents

    var offset: Int = 0
    var total: Int = 1

    fun updateButtonState() {
        canUpdate.value = comment.value != "" || score.value != "" || status.value != null
    }

    fun updateFilters(newFilters: IncidentListFilters) {
        _selectedFilters.value = newFilters
        _incidents.value = emptyList()
        resetList()
    }

    fun loadNextPage() {
        if (offset < total && !showLoader.value) {
            offset += GetIncidentsRequest().perPage
            getIncidents()
        }
    }

    fun presetFilters(statuses: List<IncidentStatus>?) {
        val str = filterForStatus ?: "WMRC"
        val st = statuses?.firstOrNull { it.refStatusCd?.lowercase()?.contains(str.lowercase()) == true }
        updateFilters(IncidentListFilters(status = st))
    }

    private fun resetList() {
        offset = 0
        total = 0
        getIncidents()
    }

/*
    private fun getIncidents() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getFilteredIncidentsUseCase.invoke(
                GetIncidentsRequest(
                    status = _selectedFilters.value?.status?.refStatusCd,
                    incidentName = if (_selectedFilters.value?.incidentName != null) "like:" + _selectedFilters.value?.incidentName else null,
                    description = if (_selectedFilters.value?.description != null) "like:" + _selectedFilters.value?.description else null,
                    endDate = _selectedFilters.value?.endDate,
                    startDate = _selectedFilters.value?.startDate,
                    incidentId = _selectedFilters.value?.incidentId?.toIntOrNull(),
                    userName = if (_selectedFilters.value?.user?.userId == -1) "IS_NULL" else _selectedFilters.value?.user?.name,
//                    userId = _userId,
                    offset = offset,
                    congregationGroupName = _selectedFilters.value?.congregation?.name,
                    scoreNr =
                        when {
                            _selectedFilters.value?.scoreFrom != null && _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}||>=::${_selectedFilters.value?.scoreFrom}"
                            _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}"
                            _selectedFilters.value?.scoreFrom != null -> ">=::${_selectedFilters.value?.scoreFrom}"
                            else -> null
                        },
                    appName = _selectedFilters.value?.appName,
                    deviceCd = _selectedFilters.value?.device?.deviceId,
                    usageTypeCd = _selectedFilters.value?.usageType?.value,
                    deviceCategoryTypeNr = _selectedFilters.value?.deviceType?.typeId,
                    source = _selectedFilters.value?.source,
                )
            ).onSuccess { result ->
                _incidents.value += result.data ?: emptyList()
                total = result.totalRecords ?: 0
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
*/

    private fun getIncidents() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getIncidentsFilteredWithEventsUseCase.invoke(
                GetIncidentsRequest(
                    status = _selectedFilters.value?.status?.refStatusCd,
                    incidentName = if (_selectedFilters.value?.incidentName != null) "like:" + _selectedFilters.value?.incidentName else null,
                    description = if (_selectedFilters.value?.description != null) "like:" + _selectedFilters.value?.description else null,
                    endDate = _selectedFilters.value?.endDate,
                    startDate = _selectedFilters.value?.startDate,
                    incidentId = _selectedFilters.value?.incidentId?.toIntOrNull(),
                    userName = if (_selectedFilters.value?.user?.userId == -1) "IS_NULL" else _selectedFilters.value?.user?.name,
//                    userId = _userId,
                    offset = offset,
                    congregationGroupName = _selectedFilters.value?.congregation?.name,
                    scoreNr =
                        when {
                            _selectedFilters.value?.scoreFrom != null && _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}||>=::${_selectedFilters.value?.scoreFrom}"
                            _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}"
                            _selectedFilters.value?.scoreFrom != null -> ">=::${_selectedFilters.value?.scoreFrom}"
                            else -> null
                        },
                    appName = _selectedFilters.value?.appName,
                    deviceCd = _selectedFilters.value?.device?.deviceId,
                    usageTypeCd = _selectedFilters.value?.usageType?.value,
                    deviceCategoryTypeNr = _selectedFilters.value?.deviceType?.typeId,
                    source = _selectedFilters.value?.source,
                )
            ).onSuccess { result ->
                _incidents.value += result.data ?: emptyList()
                total = result.totalRecords ?: 0
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    fun closeMultipleIncidents() {
        viewModelScope.launch {
            closeMultipleIncidentsLoader.value = true
            _closeIncidentUiEvent.emit(DefaultUiEvent.Loading)
            closeMultipleIncidentsUseCase.invoke(
                CloseMultipleIncidentsRequest(
                    comment = comment.value,
                    scoreAdjustNr = score.value.takeIf { it.isNotBlank() }?.toIntOrNull(),
                    updatedStatus = status.value?.refStatusCd ?: "",
                    status = _selectedFilters.value?.status?.refStatusCd,
                    incidentName = if (_selectedFilters.value?.incidentName != null) "like:" + _selectedFilters.value?.incidentName else null,
                    description = if (_selectedFilters.value?.description != null) "like:" + _selectedFilters.value?.description else null,
                    endDate = _selectedFilters.value?.endDate,
                    startDate = _selectedFilters.value?.startDate,
                    incidentId = _selectedFilters.value?.incidentId?.toIntOrNull(),
                    userName = if (_selectedFilters.value?.user?.userId == -1) "IS_NULL" else _selectedFilters.value?.user?.name,
                    congregationGroupName = _selectedFilters.value?.congregation?.name,
                    scoreNr =
                        when {
                            _selectedFilters.value?.scoreFrom != null && _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}||>=::${_selectedFilters.value?.scoreFrom}"
                            _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}"
                            _selectedFilters.value?.scoreFrom != null -> ">=::${_selectedFilters.value?.scoreFrom}"
                            else -> null
                        },
                    appName = _selectedFilters.value?.appName,
                    deviceCd = _selectedFilters.value?.device?.deviceId,
                    usageTypeCd = _selectedFilters.value?.usageType?.value,
                    deviceCategoryTypeNr = _selectedFilters.value?.deviceType?.typeId,
                    source = _selectedFilters.value?.source,
                )
            ).onSuccess { result ->
                _closeIncidentUiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))
                closeMultipleIncidentsLoader.value = false
                status.value = null
                score.value = ""
                comment.value = ""
            }.onFailure { error ->
                _closeIncidentUiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
                closeMultipleIncidentsLoader.value = false
            }
        }
    }

    // Expose target index (could also be SharedFlow if it's one-time event)
    private val _scrollToIndex = MutableStateFlow<Int?>(null)
    val scrollToIndex: StateFlow<Int?> = _scrollToIndex

    fun requestScrollTo(index: Int) {
        _scrollToIndex.value = index
    }

    // optional: clear after consumed if you don’t want repeated scrolls
    fun clearScrollRequest() {
        _scrollToIndex.value = null
    }

}