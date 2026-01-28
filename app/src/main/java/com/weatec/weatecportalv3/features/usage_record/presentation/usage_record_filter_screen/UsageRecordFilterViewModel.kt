package com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_filter_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.utils.usageTypesList
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetAllDevicesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetUserDevicesUseCase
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
class UsageRecordFilterViewModel @Inject constructor(
    private val getUsersForFilterUseCase: GetFilterUsersUseCase,
    private val getUserDevicesUseCase: GetUserDevicesUseCase,
    private val getAllDevicesUseCase: GetAllDevicesUseCase,
    private val getDeviceSourcesUseCase: GetDeviceSourcesUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(UsageRecordFilterState())
    val filtersState = _filtersState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getUsersForFilters()
        getAllDevices()
        getDeviceSources()
    }

    fun getUsersForFilters() {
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

    private suspend fun setFilterUsersState(state: DataState, data: List<User>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(usersState = state, usersList = data)
            }
        }
    }

    fun getUserDevices(userId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            setDevicesState(DataState.Loading, emptyList())
            getUserDevicesUseCase.invoke(userId = userId).onSuccess { result ->
                setDevicesState(DataState.Success, result)
            }.onFailure {
                setDevicesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    fun getAllDevices() {
        viewModelScope.launch(Dispatchers.IO) {
            setDevicesState(DataState.Loading, emptyList())
            getAllDevicesUseCase.invoke().onSuccess { result ->
                var arr = listOf(Device(name = "<No Device Name>", deviceId = -1)) + result
                setDevicesState(DataState.Success, arr)
            }.onFailure {
                setDevicesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setDevicesState(state: DataState, data: List<Device>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(devicesState = state, devicesList = data)
            }
        }
    }

    fun getDeviceSources() {
        viewModelScope.launch {
            setSourcesState(DataState.Loading, emptyList())
            getDeviceSourcesUseCase.invoke().onSuccess {
                setSourcesState(DataState.Success, it)
            }.onFailure {
                setSourcesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setSourcesState(state: DataState, data: List<DropdownItem>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(sourcesState = state, sourcesList = data)
            }
        }
    }
}

data class UsageRecordFilterState(

    val usersState: DataState = DataState.Loading,
    val usersList: List<User> = emptyList(),

    val devicesState: DataState = DataState.Loading,
    val devicesList: List<Device> = emptyList(),

    val sourcesState: DataState = DataState.Loading,
    val sourcesList: List<DropdownItem> = emptyList(),

    val typesList: List<DropdownItem> = usageTypesList
)