package com.weatec.weatecportalv3.features.incidents.presentation.incidents_list

import androidx.annotation.DrawableRes
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceTypesUseCase
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetFilteredIncidentsUseCase
import com.weatec.weatecportalv3.features.incidents.navigation.MyIncidentsList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IncidentsListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFilteredIncidentsUseCase: GetFilteredIncidentsUseCase,
//    private val getDeviceTypesUSeCase: GetDeviceTypesUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    var filterForStatus: String? = null // used when viewing incident from dashboard

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _selectedFilters = mutableStateOf<IncidentListFilters?>(null)
    val selectedFilters = _selectedFilters

    private var _incidents = mutableStateOf<List<Incident>>(emptyList())
    val incidents: MutableState<List<Incident>> = _incidents

//    private var _devicesList = mutableStateOf<List<DeviceType>>(emptyList())
//    val devicesList: MutableState<List<DeviceType>> = _devicesList

    var offset: Int = 0
    var total: Int = 1

    private var _userId: Int? = null

    val userId: Int?
        get() = _userId

    init {
        val details = savedStateHandle.toRoute<MyIncidentsList>()
        _userId = details.userId
//        getDeviceTypes()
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

    fun presetFilters(statuses: List<IncidentStatus>?, userId: Int? = null, name: String? = null) {
        val user = if(userId != null && name != null) User(userId = userId, name = name) else null // set user when viewing incident from users tab
        val str = filterForStatus ?: (if(this.userId != null) "NOT CLOSED" else "NOT CLOSED")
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

    fun getIncidents() {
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
                    deviceCd = _selectedFilters.value?.device?.deviceId,
                    scoreNr =
                        when {
                            _selectedFilters.value?.scoreFrom != null && _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}||>=::${_selectedFilters.value?.scoreFrom}"
                            _selectedFilters.value?.scoreTo != null -> "<=::${_selectedFilters.value?.scoreTo}"
                            _selectedFilters.value?.scoreFrom != null -> ">=::${_selectedFilters.value?.scoreFrom}"
                            else -> null
                        },
                    userId = _userId,
                    offset = offset
                )
            ).onSuccess { result ->
                _incidents.value = _incidents.value + (result.data ?: emptyList())
                total = result.totalRecords ?: 0
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

//    private fun getDeviceTypes() {
//        viewModelScope.launch {
//            getDeviceTypesUSeCase.invoke().onSuccess {
//                _devicesList.value = it
//            }.onFailure { }
//        }
//    }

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