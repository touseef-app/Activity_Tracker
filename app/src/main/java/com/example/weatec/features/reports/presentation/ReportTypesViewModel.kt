package com.example.weatec.features.reports.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.domain.usecase.GetAllAppGroupsUseCase
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.domain.usecase.GetAllContactsUseCase
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.ReportFilter
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.domain.usecase.GetReportTypesUseCase
import com.example.weatec.features.reports.domain.usecase.GetReportsUseCase
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.example.weatec.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.example.weatec.features.users.domain.use_case.GetUsersListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class ReportsListViewModel @Inject constructor(
//    savedStateHandle: SavedStateHandle,
    private val getReportTypesUseCase: GetReportTypesUseCase,
    private val getGroupFilterUseCase: GetCongregationGroupsUseCase,
    private val getUsersListUseCase: GetUsersListUseCase,
    private val getAllContactsUseCase: GetAllContactsUseCase,
    private val getAllAppGroupsUseCase: GetAllAppGroupsUseCase,
    private val getReportsUseCase: GetReportsUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(false)
    val selectedReportType = mutableStateOf<ReportType?>(null)
    val startDate = mutableStateOf("")
    val endDate = mutableStateOf("")
    val useAlternateEmail = mutableStateOf(true)
    val selectedCongregationGroup = mutableStateOf<CongregationGroup?>(null)
    val selectedWmrcUser = mutableStateOf<User?>(null)
    val selectedContactsList: MutableList<Contact> = mutableListOf()
    val selectedAppGroup = mutableStateOf<AppGroup?>(null)
    val selectedDeviceType = mutableStateOf<String?>(null)

    private var _reportsState = MutableStateFlow(ReportsState())
    val reportsState = _reportsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getReportTypes()
        getCongregationGroupsList()
        getWmrcUsers()
        getContacts()
        getAppGroups()
//        val details: ContactDetails = savedStateHandle.toRoute<ContactDetails>()
//        contactId = details.id
    }

    private fun getReportTypes() {
        viewModelScope.launch {
            setReportTypesState(DataState.Loading, emptyList())
            getReportTypesUseCase.invoke().onSuccess { reportTypes ->
                setReportTypesState(DataState.Success, reportTypes)
            }.onFailure {
                setReportTypesState(DataState.Error(it.message?: "Error Occurred"), emptyList())
            }
        }
    }

    private suspend fun setReportTypesState(state: DataState, data: List<ReportType>) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(reportTypesState = state, reportTypesList = data)
            }
        }
    }

    private suspend fun setSelectedFilter(filter: ReportFilter) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(reportFiler = filter)
            }
        }
    }


/////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private fun getCongregationGroupsList() {
        viewModelScope.launch {
            setCongregationGroupsState(DataState.Loading, emptyList())
            getGroupFilterUseCase.invoke(
                GetCongregationGroupsRequest(activeYN = "Y","false","CONGREGATION")
            ).onSuccess {
                setCongregationGroupsState(DataState.Success, it)
            }.onFailure {
                setCongregationGroupsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setCongregationGroupsState(state: DataState, data: List<CongregationGroup>) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(congregationGroupsState = state, congregationGroupsList = data)
            }
        }
    }

    private fun getWmrcUsers() {
        viewModelScope.launch {
            setWmrcUsersState(DataState.Loading, emptyList())
            getUsersListUseCase.invoke(
                GetUsersRequest( roleId = 7, pagination = "false" )
            )
            .onSuccess { result ->
                setWmrcUsersState(DataState.Success, result)
            }.onFailure { error ->
                    setWmrcUsersState(DataState.Error(error.message ?: "No users found"), emptyList())
            }
        }
    }

    private suspend fun setWmrcUsersState(state: DataState, data: List<User>) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(wmrcUsersState = state, wmrcUsersList = data)
            }
        }
    }

    private fun getContacts() {
        viewModelScope.launch {
            setContactsState(DataState.Loading, emptyList())
            getAllContactsUseCase.invoke( order = "desc", pagination = false )
            .onSuccess { result ->
                setContactsState(DataState.Success, result)
            }.onFailure { error ->
                    setContactsState(DataState.Error(error.message ?: "No contacts found"), emptyList())
            }
        }
    }

    private suspend fun setContactsState(state: DataState, data: List<Contact>) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(contactsState = state, contactsList = data)
            }
        }
    }

    private fun getAppGroups() {
        viewModelScope.launch {
            setAppGroupsState(DataState.Loading, emptyList())
            getAllAppGroupsUseCase.invoke()
            .onSuccess { result ->
                setAppGroupsState(DataState.Success, result)
            }.onFailure { error ->
                    setAppGroupsState(DataState.Error(error.message ?: "No app group found"), emptyList())
            }
        }
    }

    private suspend fun setAppGroupsState(state: DataState, data: List<AppGroup>) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(appGroupsState = state, appGroupsList = data)
            }
        }
    }

    fun updateFilter(reportCode: String?){
        viewModelScope.launch {
            setSelectedFilter(getFiltersForReport(reportCode))
        }
    }

    private fun getFiltersForReport(reportCode: String?): ReportFilter {
        return when (reportCode) {
            "incidentAnalysis", "scoreChangeAnalysis", "incidentsProcessedByWmrc",
            "incidentsProcessedByInitialReview", "localIncidentsProcessedByWmrc",
            "urlsVsIncidents", "systemReport"  -> ReportFilter.DateRange

            "initialReviewsByCongregation", "localReviewsByCongregation" -> ReportFilter.DateRangeWithWmrcCongregation

            "wmrcResponseTimes" -> ReportFilter.DateRangeWithWmrc

            "userList" -> ReportFilter.UserTypeWithInactiveDevicesCheckbox

            "alternateIncidentNotification" -> ReportFilter.ContactsWithAlternateEmailRadio

            "districtGroupUserReport" -> ReportFilter.CurrentUser

            "appListReport" -> ReportFilter.AppList

            "newUserReport" -> ReportFilter.MonthAndYear

            "specificAppUsersReport" -> ReportFilter.DateRangeAppPackageAppGroupDeviceType

            else -> ReportFilter.None
        }
    }
}

data class ReportsState(

    val reportFiler: ReportFilter = ReportFilter.None,

    val reportTypesState: DataState = DataState.Idle,
    val reportTypesList: List<ReportType> = emptyList(),

    val congregationGroupsState: DataState = DataState.Idle,
    val congregationGroupsList: List<CongregationGroup> = emptyList(),

    val wmrcUsersState: DataState = DataState.Idle,
    val wmrcUsersList: List<User> = emptyList(),

    val contactsState: DataState = DataState.Idle,
    val contactsList: List<Contact> = emptyList(),

    val appGroupsState: DataState = DataState.Idle,
    val appGroupsList: List<AppGroup> = emptyList(),

    )
