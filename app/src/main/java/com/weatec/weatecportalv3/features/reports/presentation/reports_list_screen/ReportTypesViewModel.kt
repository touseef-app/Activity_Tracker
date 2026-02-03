package com.weatec.weatecportalv3.features.reports.presentation.reports_list_screen

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.utils.formatDate
import com.weatec.weatecportalv3.core.utils.getCurrentDate
import com.weatec.weatecportalv3.core.utils.getCurrentYear
import com.weatec.weatecportalv3.core.utils.getDateDaysAgo
import com.weatec.weatecportalv3.core.utils.getMonthsMap
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.data.api.GetAppsRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAllAppGroupsUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppsUseCase
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.reports.data.ReportFilter
import com.weatec.weatecportalv3.features.reports.data.api.ReportType
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetReportTypesUseCase
import com.weatec.weatecportalv3.features.users.data.api.GetUsersRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceTypesUseCase
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsStatusUseCase
import com.weatec.weatecportalv3.features.reports.data.api.UpdateContactNotificationRequest
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetAltIncidentContactsUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.UpdateContactNotificationUseCase
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUsersListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class ReportsListViewModel @Inject constructor(
//    savedStateHandle: SavedStateHandle,
    private val getReportTypesUseCase: GetReportTypesUseCase,
    private val getGroupFilterUseCase: GetCongregationGroupsUseCase,
    private val getUsersListUseCase: GetUsersListUseCase,
    private val getAltIncidentContactsUseCase: GetAltIncidentContactsUseCase,
    private val getAllAppGroupsUseCase: GetAllAppGroupsUseCase,
    private val updateContactNotificationUseCase: UpdateContactNotificationUseCase,
    private val getAppsUseCase: GetAppsUseCase,
    private val getDeviceTypesUseCase: GetDeviceTypesUseCase,
    private val getIncidentsStatusUseCase: GetIncidentsStatusUseCase,
) : ViewModel() {

    private val daysAgo : Date = getDateDaysAgo(7)
    val showLoader = mutableStateOf(false)
    val isFormSubmitted = mutableStateOf(false)
    private var appsCurrentPage: Int = 1
    private var appsTotalPages: Int = 1

    val selectedReportType = mutableStateOf<ReportType?>(null)
    val startDate = mutableStateOf(
        formatDate(
            daysAgo,
            UsageRecordListFilters.Companion.DATE_FORMAT
        )
    )
    val endDate = mutableStateOf(getCurrentDate(UsageRecordListFilters.Companion.DATE_FORMAT))
    val selectedCongregationGroup = mutableStateOf<CongregationGroup?>(null)
    val selectedWmrcUser = mutableStateOf<User?>(null)
    val selectedRole = mutableStateOf<String?>("ALL")
    val selectedMonth = mutableStateOf<Pair<String, Int>?>(null)
    val selectedYear = mutableStateOf<Int?>(null)
    val selectedIncidentStatus = mutableStateOf<IncidentStatus?>(null)
    val includeInactiveDevices = mutableStateOf(false)
    val useAlternateEmail = mutableStateOf(true)
    val selectedContactsList: MutableList<Contact> = mutableListOf()
    val selectedApp = mutableStateOf<App?>(null)
    val selectedAppGroup = mutableStateOf<AppGroup?>(null)
    val selectedDeviceType = mutableStateOf<DeviceType?>(null)

    val tempContactsList: SnapshotStateList<Contact> = mutableStateListOf()


    val months : List<Pair<String, Int>> = getMonthsMap()
    private val currentYear = getCurrentYear()
    val yearsList = (2023..currentYear).toList()

    private var _reportsState = MutableStateFlow(ReportsState())
    val reportsState = _reportsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getReportTypes()
        getCongregationGroupsList()
        getWmrcUsers()
        getContacts()
        getAppGroups()
        getAppsList(appsCurrentPage)
        getDeviceTypes()
        getStatuses()
    }

    fun loadAppsNextPage() {
        if (appsCurrentPage < appsTotalPages) {
            getAppsList(page = appsCurrentPage + 1)
        }
    }

    private fun getReportTypes() {
        viewModelScope.launch {
            setReportTypesState(DataState.Loading, emptyList())
            getReportTypesUseCase.invoke().onSuccess { reportTypes ->
                if (PermissionsManager.canViewModule(Module.DevicesHighScoring.List)){
                    val deviceHighScoringReport = ReportType(
                        "Devices High Scoring",
                        "devicesHighScoring",
                        "This report lists the high scoring devices"
                    )
                    val updatedList = reportTypes + listOf(deviceHighScoringReport)
                    setReportTypesState(DataState.Success, updatedList)
                } else{
                    setReportTypesState(DataState.Success, reportTypes)
                }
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


    private fun getCongregationGroupsList() {
        viewModelScope.launch {
            setCongregationGroupsState(DataState.Loading, emptyList())
            getGroupFilterUseCase.invoke(
                GetCongregationGroupsRequest(
                    activeYN = "Y",
                    "false",
                    "CONGREGATION",
                    sort = "name_tx",
                    order = "asc"
                )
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
                GetUsersRequest(roleId = 7, pagination = "false")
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

    fun updateContactNotification() {
        viewModelScope.launch {
            setContactsNotificationState(DataState.Loading)
            val userIds: List<Int> = selectedContactsList.map { it.contactId }
            updateContactNotificationUseCase.invoke(
                UpdateContactNotificationRequest(
                    userIds,
                    smsAlertYn = if (useAlternateEmail.value) "Y" else "N"
                )
            )
            .onSuccess { result ->
                setContactsNotificationState(DataState.SuccessWithMessage(result))
            }.onFailure { error ->
                    setContactsNotificationState(DataState.Error(error.message ?: "No contacts found"))
            }
        }
    }

    private suspend fun setContactsNotificationState(state: DataState) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(updateContactNotificationState = state)
            }
        }
    }

    private fun getContacts() {
        viewModelScope.launch {
            setContactsState(DataState.Loading, emptyList())
            getAltIncidentContactsUseCase.invoke( order = "desc", pagination = false, export = null )
            .onSuccess { result ->
                setContactsState(DataState.Success, result)
                tempContactsList.addAll(result)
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

    fun updateTempContactsList() {
        tempContactsList.clear()
        tempContactsList.addAll(_reportsState.value.contactsList.filterNot {
            selectedContactsList.contains(
                it
            )
        })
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

    private fun getAppsList(page: Int) {
        viewModelScope.launch {
            setAppsListState(DataState.Loading, emptyList())
            getAppsUseCase.invoke(
                GetAppsRequest(
                    page = page
                )
            )
            .onSuccess { result ->
                appsCurrentPage = result.currentPage
                appsTotalPages = result.totalPages
                setAppsListState(DataState.Success, result.data ?: emptyList())
            }.onFailure { error ->
                    setAppsListState(DataState.Error(error.message ?: "No app found"), emptyList())
            }
        }
    }

    private suspend fun setAppsListState(state: DataState, data: List<App>) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(appsListState = state, appsList = it.appsList + data)
            }
        }
    }

    private fun getDeviceTypes() {
        viewModelScope.launch {
            setDeviceTypesState(DataState.Loading, emptyList())
            getDeviceTypesUseCase.invoke()
            .onSuccess { result ->
                setDeviceTypesState(DataState.Success, result)
            }.onFailure { error ->
                    setDeviceTypesState(DataState.Error(error.message ?: "No app found"), emptyList())
            }
        }
    }

    private suspend fun setDeviceTypesState(state: DataState, data: List<DeviceType>) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(deviceTypesState = state, deviceTypesList = data)
            }
        }
    }

    private fun getStatuses() {
        viewModelScope.launch {
            setStatusesState(DataState.Loading, emptyList())
            getIncidentsStatusUseCase.invoke().onSuccess {
                val arr = listOf(
                    IncidentStatus(description = "All")
                ) + it
                setStatusesState(DataState.Success, arr)
            }.onFailure {
                setStatusesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setStatusesState(state: DataState, data: List<IncidentStatus>) {
        dataStateMutex.withLock {
            _reportsState.update {
                it.copy(incidentStatusState = state, incidentStatusList = data)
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
            "urlsVsIncidents", "systemReport", "wmrcAvgResponseTime",
            "commentRequest", "openIncidentsWMRC" -> ReportFilter.DateRange

            "devicesHighScoring" -> ReportFilter.StartDateOnly
            "initialReviewsByCongregation", "localReviewsByCongregation" -> ReportFilter.DateRangeWithWmrcCongregation

            "wmrcResponseTimes" -> ReportFilter.DateRangeWithWmrc

            "userList" -> ReportFilter.UserTypeWithInactiveDevicesCheckbox

            "alternateIncidentNotification" -> ReportFilter.ContactsWithAlternateEmailRadio

            "districtGroupUserReport" -> ReportFilter.CurrentUser

            "appListReport" -> ReportFilter.AppList

            "newUserReport" -> ReportFilter.MonthAndYear

            "incidentCountWMRCGroup" -> ReportFilter.MonthAndStatus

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

    val appsListState: DataState = DataState.Idle,
    val appsList: List<App> = emptyList(),

    val deviceTypesState: DataState = DataState.Idle,
    val deviceTypesList: List<DeviceType> = emptyList(),

    val updateContactNotificationState: DataState = DataState.Idle,

    val incidentStatusState: DataState = DataState.Idle,
    val incidentStatusList: List<IncidentStatus> = emptyList(),

    )
