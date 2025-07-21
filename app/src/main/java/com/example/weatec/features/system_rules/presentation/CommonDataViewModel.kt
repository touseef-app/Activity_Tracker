package com.example.weatec.features.system_rules.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.domain.use_case.GetAllCongregationGroupsUseCase
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.domain.use_case.GetAllDevicesUseCase
import com.example.weatec.features.settings.domain.usecase.GetModulesUseCase
import com.example.weatec.features.settings.domain.usecase.GetTypesUseCase
import com.example.weatec.features.system_rules.data.RuleType
import com.example.weatec.features.system_rules.domain.usecase.GetRuleTypesUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetFilterUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
    private val getAllDevicesUseCase: GetAllDevicesUseCase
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
                it.copy(usersState = state, usersList = data)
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
                it.copy(devicesState = state, devicesList = data)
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
    val usersList: List<User> = emptyList(),

    val devicesState: DataState = DataState.Idle,
    val devicesList: List<Device> = emptyList()

)