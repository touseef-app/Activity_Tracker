package com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.utils.usageTypesList
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetAllDevicesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceTypesUseCase
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsStatusUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetFilterUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import kotlin.collections.plus


@HiltViewModel
class IncidentListFilterViewModel @Inject constructor(
    private val getUsersForFilterUseCase: GetFilterUsersUseCase,
    private val getIncidentsStatusUseCase: GetIncidentsStatusUseCase,
    private val getCongregationGroupsUseCase: GetCongregationGroupsUseCase,
    private val getDeviceTypesUseCase: GetDeviceTypesUseCase,
    private val getAllDevicesUseCase: GetAllDevicesUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(IncidentFilterState())
    val filtersState = _filtersState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getStatuses()
        getDevices()
        getDeviceTypes()
        getCongregationGroupsList()
    }

    fun loadData() {
        if (_filtersState.value.usersState == DataState.Idle) {
            getUsersForFilters()
        }
    }

    private fun getStatuses() {
        viewModelScope.launch {
            setStatusesState(DataState.Loading, emptyList())
            getIncidentsStatusUseCase.invoke().onSuccess {
                var arr = listOf(
                    IncidentStatus(refStatusCd = "Not Closed", description = "NOT CLOSED"),
                    IncidentStatus(refStatusCd = "ALL", description = "ALL")
                ) + it
                setStatusesState(DataState.Success, arr)
            }.onFailure {
                setStatusesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setStatusesState(state: DataState, data: List<IncidentStatus>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(statusesState = state, statusesList = data)
            }
        }
    }

    private suspend fun setFilterUsersState(state: DataState, data: List<User>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(usersState = state, usersList = data)
            }
        }
    }

    private fun getUsersForFilters() {
        viewModelScope.launch(Dispatchers.IO) {
            setFilterUsersState(DataState.Loading, emptyList())
            getUsersForFilterUseCase.invoke(selectFields = "users.user_id,users.name_tx").onSuccess { result ->
                var arr = listOf(User(name = "<No User Name>", userId = -1)) + result
                setFilterUsersState(DataState.Success, arr)
            }.onFailure {
                setFilterUsersState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun getCongregationGroupsList() {
        viewModelScope.launch {
            setCongregationGroupsState(DataState.Loading, emptyList())
            getCongregationGroupsUseCase.invoke(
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
            _filtersState.update {
                it.copy(congregationGroupsState = state, congregationGroupsList = data)
            }
        }
    }

    private fun getDeviceTypes() {
        viewModelScope.launch {
            setDeviceTypesState(DataState.Loading, emptyList())
            getDeviceTypesUseCase.invoke().onSuccess {
                setDeviceTypesState(DataState.Success, it)
            }.onFailure {
                setDeviceTypesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setDeviceTypesState(state: DataState, data: List<DeviceType>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(deviceTypesState = state, deviceTypesList = data)
            }
        }
    }

    private fun getDevices() {
        viewModelScope.launch {
            setDevicesState(DataState.Loading, emptyList())
            getAllDevicesUseCase.invoke().onSuccess {
                setDevicesState(DataState.Success, it)
            }.onFailure {
                setDevicesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setDevicesState(state: DataState, data: List<Device>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(devicesState = state, devicesList = data )
            }
        }
    }


}

data class IncidentFilterState(

    val usersState: DataState = DataState.Idle,
    val usersList: List<User> = emptyList(),

    val statusesState: DataState = DataState.Loading,
    val statusesList: List<IncidentStatus> = emptyList(),

    val congregationGroupsState: DataState = DataState.Loading,
    val congregationGroupsList: List<CongregationGroup> = emptyList(),

    val deviceTypesState: DataState = DataState.Loading,
    val deviceTypesList: List<DeviceType> = emptyList(),

    val devicesState: DataState = DataState.Loading,
    val devicesList: List<Device> = emptyList(),

    val usageTypeList: List<DropdownItem> = usageTypesList,

    val sourcesList: List<String> = listOf( "EA", "SA" )

)