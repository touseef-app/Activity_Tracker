package com.example.weatec.features.incidents.presentation.close_multiple_incidents

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.User
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.data.IncidentListFilters
import com.example.weatec.features.incidents.data.IncidentStatus
import com.example.weatec.features.incidents.data.api.GetIncidentsRequest
import com.example.weatec.features.incidents.domain.use_case.GetFilteredIncidentsUseCase
import com.example.weatec.features.incidents.navigation.MyIncidentsList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CloseMultipleIncidentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFilteredIncidentsUseCase: GetFilteredIncidentsUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(true)
    val score = mutableStateOf("")
    val comment = mutableStateOf("")
    val status = mutableStateOf<IncidentStatus?>(null)

    var filterForStatus: String? = null // used when viewing incident from dashboard

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _selectedFilters = mutableStateOf<IncidentListFilters?>(null)
    val selectedFilters = _selectedFilters

    private var _incidents = mutableStateOf<List<Incident>>(emptyList())
    val incidents: MutableState<List<Incident>> = _incidents

    var offset: Int = 0
    var total: Int = 1

    private var _userId: Int? = null

    val userId: Int?
        get() = _userId

    init {
        val details = savedStateHandle.toRoute<MyIncidentsList>()
        _userId = details.userId
    }

    fun updateFilters(newFilters: IncidentListFilters) {
        _selectedFilters.value = newFilters
        _incidents.value = emptyList()
        resetList()
    }

    fun loadNextPage() {
        if (offset < total) {
            offset += GetIncidentsRequest().perPage
            getIncidents()
        }
    }

    fun presetFilters(statuses: List<IncidentStatus>?, userId: Int? = null, name: String? = null) {
        val user = if(userId != null && name != null) User(userId = userId, name = name) else null // set user when viewing incident from users tab
        val str = filterForStatus ?: (if(this.userId != null) "NOT CLOSED" else "WMRC")
        val st = statuses?.firstOrNull {
            it.refStatusCd?.lowercase()?.contains(str.lowercase()) == true
        }
        updateFilters(IncidentListFilters(status = st, user = user))
    }

    private fun resetList() {
        offset = 0
        total = 0
        getIncidents()
    }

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
                    // Todo uncomment GetIncidentsRequest params to get incidents
//                    congregationGroupName = _selectedFilters.value?.congregation?.name,
//                    scoreNr =
//                        when {
//                            _selectedFilters.value?.scoreFrom != null && _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}||>=::${_selectedFilters.value?.scoreFrom}"
//                            _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}"
//                            _selectedFilters.value?.scoreFrom != null -> ">=::${_selectedFilters.value?.scoreFrom}"
//                            else -> null
//                        },
//                    appName = _selectedFilters.value?.appName,
//                    deviceCd = _selectedFilters.value?.device?.deviceId,
//                    usageTypeCd = _selectedFilters.value?.usageType?.value,
//                    deviceCategoryTypeNr = _selectedFilters.value?.deviceType?.typeId,
//                    source = _selectedFilters.value?.source,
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

}