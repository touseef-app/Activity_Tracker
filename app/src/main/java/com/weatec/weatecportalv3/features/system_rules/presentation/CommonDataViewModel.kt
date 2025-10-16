package com.weatec.weatecportalv3.features.system_rules.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAllAppGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetAllCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetAllDevicesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceTypesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetUserDevicesUseCase
import com.weatec.weatecportalv3.features.system_rules.data.RuleDevice
import com.weatec.weatecportalv3.features.system_rules.data.RuleType
import com.weatec.weatecportalv3.features.system_rules.data.RuleUser
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetRuleTypesUseCase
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

@HiltViewModel
class CommonDataViewModel @Inject constructor(
    private val getAllCongregationGroupsUseCase: GetAllCongregationGroupsUseCase,
    private val getRuleTypesUseCase: GetRuleTypesUseCase,
    private val getFilterUsersUseCase: GetFilterUsersUseCase,
    private val getAllDevicesUseCase: GetAllDevicesUseCase,
    private val getDeviceTypesUseCase: GetDeviceTypesUseCase,
    private val getAllAppGroupsUseCase: GetAllAppGroupsUseCase,
    private val getDeviceSourcesUseCase: GetDeviceSourcesUseCase,
    private val getUserDevicesUseCase: GetUserDevicesUseCase,
) : ViewModel() {

    private val dataStateMutex = Mutex()
    private var _dataState = MutableStateFlow(CommonDataState())
    val dataState = _dataState.asStateFlow()

    fun getRuleTypes() {
        if (_dataState.value.ruleTypesState == DataState.Idle) {
            viewModelScope.launch {
                setRuleTypesState(DataState.Loading, emptyList())
                getRuleTypesUseCase.invoke().onSuccess {
                    setRuleTypesState(DataState.Success, it)
                }.onFailure {
                    setRuleTypesState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setRuleTypesState(state: DataState, data: List<RuleType>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(ruleTypesState = state, ruleTypes = data)
            }
        }
    }

    fun getGroups() {
        if (_dataState.value.groupsState == DataState.Idle) {
            viewModelScope.launch {
                setGroupsState(DataState.Loading, emptyList())
                getAllCongregationGroupsUseCase.invoke().onSuccess {
                    setGroupsState(DataState.Success, it)
                }.onFailure {
                    setGroupsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setGroupsState(state: DataState, data: List<CongregationGroup>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(groupsState = state, groupsList = data)
            }
        }
    }

    fun getUsers() {
        if (_dataState.value.usersState == DataState.Idle) {
            viewModelScope.launch {
                setUsersState(DataState.Loading, emptyList())
                getFilterUsersUseCase.invoke().onSuccess {
                    setUsersState(DataState.Success, it)
                }.onFailure {
                    setUsersState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setUsersState(state: DataState, data: List<User>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(
                    usersState = state,
                    usersList = data.map { RuleUser(userId = it.userId, name = it.name) })
            }
        }
    }

    fun getDevices() {
        if (_dataState.value.devicesState == DataState.Idle) {
            viewModelScope.launch {
                setDevicesState(DataState.Loading, emptyList())
                getAllDevicesUseCase.invoke().onSuccess {
                    setDevicesState(DataState.Success, it)
                }.onFailure {
                    setDevicesState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setDevicesState(state: DataState, data: List<Device>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(devicesState = state, devicesList = data.map {
                    RuleDevice(
                        deviceId = it.deviceId,
                        name = it.name
                    )
                })
            }
        }
    }

    fun getDeviceTypes() {
        if (_dataState.value.devicesTypesState == DataState.Idle) {
            viewModelScope.launch {
                setDeviceTypesState(DataState.Loading, emptyList())
                getDeviceTypesUseCase.invoke().onSuccess {
                    setDeviceTypesState(DataState.Success, it)
                }.onFailure {
                    setDeviceTypesState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setDeviceTypesState(state: DataState, data: List<DeviceType>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(devicesTypesState = state, devicesTypesList = data)
            }
        }
    }

    fun getAppGroups() {
        if (_dataState.value.appGroupsState == DataState.Idle) {
            viewModelScope.launch {
                setAppGroupsState(DataState.Loading, emptyList())
                getAllAppGroupsUseCase.invoke().onSuccess {
                    setAppGroupsState(DataState.Success, it)
                }.onFailure {
                    setAppGroupsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setAppGroupsState(state: DataState, data: List<AppGroup>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(appGroupsState = state, appGroupsList = data)
            }
        }
    }

    fun getDevicesSources() {
        if (_dataState.value.deviceSourcesState == DataState.Idle) {
            viewModelScope.launch {
                setDeviceSourcesState(DataState.Loading, emptyList())
                getDeviceSourcesUseCase.invoke().onSuccess {
                    setDeviceSourcesState(DataState.Success, it)
                }.onFailure {
                    setDeviceSourcesState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setDeviceSourcesState(state: DataState, data: List<DropdownItem>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(deviceSourcesState = state, deviceSourcesList = data)
            }
        }
    }

    fun getUserDevices(userId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            setUserDevicesState(DataState.Loading, emptyList())
            getUserDevicesUseCase.invoke(userId = userId).onSuccess { result ->
                setUserDevicesState(DataState.Success, result)
            }.onFailure {
                setUserDevicesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setUserDevicesState(state: DataState, data: List<Device>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(userDevicesState = state, userDevicesList = data.map {
                    RuleDevice(
                        deviceId = it.deviceId,
                        name = it.name
                    )
                })
            }
        }
    }

}

data class CommonDataState(

    val ruleTypesState: DataState = DataState.Idle,
    val ruleTypes: List<RuleType> = emptyList(),

    val groupsState: DataState = DataState.Idle,
    val groupsList: List<CongregationGroup> = emptyList(),

    val usersState: DataState = DataState.Idle,
    val usersList: List<RuleUser> = emptyList(),

    val devicesState: DataState = DataState.Idle,
    val devicesList: List<RuleDevice> = emptyList(),

    val userDevicesState: DataState = DataState.Idle,
    val userDevicesList: List<RuleDevice> = emptyList(),

    val devicesTypesState: DataState = DataState.Idle,
    val devicesTypesList: List<DeviceType> = emptyList(),

    val appGroupsState: DataState = DataState.Idle,
    val appGroupsList: List<AppGroup> = emptyList(),

    val deviceSourcesState: DataState = DataState.Idle,
    val deviceSourcesList: List<DropdownItem> = emptyList()

)