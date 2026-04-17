package com.weatec.weatecportalv3.features.incidents.presentation.unreviewed_flags

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.getEventDateRange
import com.weatec.weatecportalv3.features.dashboard.data.api.StatusWiseIncident
import com.weatec.weatecportalv3.features.dashboard.domain.use_case.GetIncidentStatusWiseUseCase
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentRequest
import com.weatec.weatecportalv3.features.incidents.domain.use_case.ClearIncidentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetUnreviewedFlagsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.SkipIncidentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdateIncidentUseCase
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters.Companion.DATE_FORMAT
import com.weatec.weatecportalv3.features.usage_record.data.api.GetEventsRequest
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetFilteredEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class UnreviewedFlagsViewModel @Inject constructor(
    private val getIncidentStatusWiseUseCase: GetIncidentStatusWiseUseCase,
    private val getUnreviewedFlagsUseCase: GetUnreviewedFlagsUseCase,
    private val skipIncidentUseCase: SkipIncidentUseCase,
    private val updateIncidentUseCase: UpdateIncidentUseCase,
    private val getFilteredEventsUseCase: GetFilteredEventsUseCase,
//    private val getEventRulesUseCase: GetEventRulesUseCase,
//    private val getEventCategoriesUseCase: GetEventCategoriesUseCase,
    private val clearIncidentUseCase: ClearIncidentUseCase,
) : ViewModel() {

    private var _unreviewedIncidentStateState = MutableStateFlow(UnreviewedIncidentState())
    val unreviewedIncidentState = _unreviewedIncidentStateState.asStateFlow()
    private val dataStateMutex = Mutex()
    private var currentJob: Job? = null

    val showLoader = mutableStateOf(false)
    val comment = mutableStateOf("")
    val selectedEventForDialogue = mutableStateOf<Event?>(null)
    val selectedEventIdToExpandCard = mutableStateOf<Int?>(null)

    init {
        refreshAll()
    }

    fun refreshAll() {
        currentJob?.cancel()

        currentJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                getIncidentStatusWise()
            } catch (_: CancellationException) {
                // Expected when cancelling
            }
        }
    }

    private suspend fun setStatusWiseIncidentState(state: DataState, data: StatusWiseIncident?) {
        dataStateMutex.withLock {
            _unreviewedIncidentStateState.update {
                it.copy(
                    statusWiseIncidentState = state, statusWiseIncidentCount = data
                        ?: _unreviewedIncidentStateState.value.statusWiseIncidentCount
                )
            }
        }
    }

    private suspend fun getIncidentStatusWise() {
            setStatusWiseIncidentState(DataState.Loading, null)
            getIncidentStatusWiseUseCase.invoke()
                .onSuccess {
                    setStatusWiseIncidentState(DataState.Success, it.firstOrNull())
                    it.firstOrNull()?.openCount?.let { openCount ->
                        if (openCount > 0) {
                            getUnreviewedIncidents()
                        }
                    }
                }
                .onFailure {
                    setStatusWiseIncidentState(DataState.Error(it.message ?: ""), null)
                }
    }

    private suspend fun setUnreviewedFlagsState(state: DataState, data: Incident?) {
        dataStateMutex.withLock {
            _unreviewedIncidentStateState.update {
                it.copy(unreviewedIncidentState = state, unreviewedIncident = data)
            }
        }
    }

    private suspend fun getUnreviewedIncidents() {
            setUnreviewedFlagsState(DataState.Loading, null)
            getUnreviewedFlagsUseCase.invoke().onSuccess {
                setUnreviewedFlagsState(DataState.Success, it.incidents.firstOrNull())

//                it.incidents.firstOrNull()?.incidentId?.let {
//                    getUsageOnIncident(it)
//                }
                it.incidents.firstOrNull()?.let { incident ->
                    val id = incident.incidentId ?: return@let
                    val eventDate = incident.eventDate

                    getUsageOnIncident(id, eventDate)
                }
            }.onFailure {
                setUnreviewedFlagsState(DataState.Error(it.message ?: ""), null)
            }
    }

    private suspend fun setSkipIncidentState(state: DataState) {
        dataStateMutex.withLock {
            _unreviewedIncidentStateState.update {
                it.copy(skipIncidentState = state)
            }
        }
    }

    fun skipIncident(incidentId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            setSkipIncidentState(DataState.Loading)
            skipIncidentUseCase.invoke(incidentId).onSuccess {
                setSkipIncidentState(DataState.SuccessWithMessage(it))
                refreshAll()
            }.onFailure {
                setSkipIncidentState(DataState.Error(it.message ?: ""))
            }
        }
    }

    private suspend fun setUpdateIncidentState(state: DataState) {
        dataStateMutex.withLock {
            _unreviewedIncidentStateState.update {
                it.copy(updateIncidentState = state)
            }
        }
    }

    fun updateIncident(refStatusCd: String) {
        viewModelScope.launch(Dispatchers.IO) {
            setUpdateIncidentState(DataState.Loading)
            updateIncidentUseCase.invoke(
                UpdateIncidentRequest(
                    id = unreviewedIncidentState.value.unreviewedIncident?.incidentId ?: -1,
                    comment = comment.value,
                    refStatusCd = refStatusCd,
                    actionType = "SENTTOLOCAL"
                )
            ).onSuccess {
                comment.value = ""
                setUpdateIncidentState(DataState.Success)
                refreshAll()
            }.onFailure {
                setUpdateIncidentState(DataState.Error(it.message ?: ""))
            }
        }
    }

    private suspend fun setUsageState(state: DataState, data: List<Event>) {
        dataStateMutex.withLock {
            _unreviewedIncidentStateState.update {
                it.copy(usageState = state, usageOnIncidentList = data)
            }
        }
    }

    private suspend fun getUsageOnIncident(incidentId: Int, eventDate: String?) {
            setUsageState(DataState.Loading, emptyList())
        val dateFilter = eventDate
            ?.let { getEventDateRange(it, DATE_FORMAT) }
            ?.let { (startDate, endDate) ->
                "<=::$endDate||>=::$startDate"
            }
            getFilteredEventsUseCase.invoke(
                GetEventsRequest(
                    incidentId = incidentId.toString(),
                    pagination = "false",
                    date = dateFilter,
                )
            ).onSuccess {
                setUsageState(DataState.Success, it.data ?: emptyList())
            }.onFailure {
                setUsageState(DataState.Error(it.message ?: ""), emptyList())
            }
    }

//    private suspend fun setUsageRulesState(state: DataState, data: List<Rule>) {
//        dataStateMutex.withLock {
//            _unreviewedIncidentStateState.update {
//                it.copy(usageRulesState = state, usageRulesList = data)
//            }
//        }
//    }
//
//    fun getUsageRules(eventId: Int) {
//        viewModelScope.launch(Dispatchers.IO) {
//            setUsageRulesState(DataState.Loading, emptyList())
//            getEventRulesUseCase.invoke(
//                eventId
//            ).onSuccess {
//                setUsageRulesState(DataState.Success, it)
//            }.onFailure {
//                setUsageRulesState(DataState.Error(it.message ?: ""), emptyList())
//            }
//        }
//    }
//
//    private suspend fun setUsageCategoriesState(state: DataState, data: List<EventCategory>) {
//        dataStateMutex.withLock {
//            _unreviewedIncidentStateState.update {
//                it.copy(usageCategoriesState = state, usageCategoriesList = data)
//            }
//        }
//    }
//
//    fun getUsageCategories(eventId: Int) {
//        viewModelScope.launch(Dispatchers.IO) {
//            setUsageCategoriesState(DataState.Loading, emptyList())
//            getEventCategoriesUseCase.invoke(
//                eventId
//            ).onSuccess {
//                setUsageCategoriesState(DataState.Success, it)
//            }.onFailure {
//                setUsageCategoriesState(DataState.Error(it.message ?: ""), emptyList())
//            }
//        }
//    }

    private suspend fun setClearIncidentState(state: DataState) {
        dataStateMutex.withLock {
            _unreviewedIncidentStateState.update {
                it.copy(clearIncidentState = state)
            }
        }
    }

    fun clearIncident(incidentId: Int, deviceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            setClearIncidentState(DataState.Loading)
            clearIncidentUseCase.invoke(
                incidentId, comment = comment.value,
                deviceId = deviceId
            ).onSuccess {
                setClearIncidentState(DataState.SuccessWithMessage(it))
                refreshAll()
            }.onFailure {
                setClearIncidentState(DataState.Error(it.message ?: ""))
            }
        }
    }

}

data class UnreviewedIncidentState(

    val skipIncidentState: DataState = DataState.Idle,

    val unreviewedIncidentState: DataState = DataState.Idle,
    val unreviewedIncident: Incident? = null,

    val updateIncidentState: DataState = DataState.Idle,

    val statusWiseIncidentState: DataState = DataState.Loading,
    val statusWiseIncidentCount: StatusWiseIncident? = null,

    val usageState: DataState = DataState.Loading,
    val usageOnIncidentList: List<Event> = emptyList(),

//    val usageRulesState: DataState = DataState.Idle,
//    val usageRulesList: List<Rule> = emptyList(),
//
//    val usageCategoriesState: DataState = DataState.Idle,
//    val usageCategoriesList: List<EventCategory> = emptyList(),

    val clearIncidentState: DataState = DataState.Idle,

    )