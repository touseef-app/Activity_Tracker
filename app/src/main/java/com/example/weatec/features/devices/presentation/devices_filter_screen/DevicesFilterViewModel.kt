package com.example.weatec.features.devices.presentation.devices_filter_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.DropdownItem
import com.example.weatec.features.devices.data.DeviceType
import com.example.weatec.features.devices.domain.use_case.GetDevicePlatformsUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceTypesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class DevicesFilterViewModel @Inject constructor(
    private val getDeviceSourcesUseCase: GetDeviceSourcesUseCase,
    private val getDevicePlatformsUseCase: GetDevicePlatformsUseCase,
    private val getDeviceTypesUSeCase: GetDeviceTypesUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(DevicesFilterState())
    val filtersState = _filtersState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getDeviceSources()
        getDevicePlatforms()
        getDeviceTypes()
    }


    private fun getDeviceSources() {
        viewModelScope.launch {
            setSourcesState(DataState.Loading, emptyList())
            getDeviceSourcesUseCase.invoke().onSuccess {
                setSourcesState(DataState.Success, it)
            }.onFailure {
                setSourcesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun getDevicePlatforms() {
        viewModelScope.launch {
            setPlatformsState(DataState.Loading, emptyList())
            getDevicePlatformsUseCase.invoke().onSuccess {
                setPlatformsState(DataState.Success, it)
            }.onFailure {
                setPlatformsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setPlatformsState(state: DataState, data: List<DropdownItem>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(platformsState = state, platformsList = data)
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

    private fun getDeviceTypes() {
        viewModelScope.launch {
            setDevicesState(DataState.Idle, emptyList())
            getDeviceTypesUSeCase.invoke().onSuccess {
                setDevicesState(DataState.Success, it)
            }.onFailure {
                setDevicesState(DataState.Error(it.message ?: "No device types found."), emptyList())
            }
        }
    }

    private suspend fun setDevicesState(state: DataState, data: List<DeviceType>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(devicesState = state, devicesList = data)
            }
        }
    }

}

data class DevicesFilterState(

    val platformsState: DataState = DataState.Loading,
    val platformsList: List<DropdownItem> = emptyList(),

    val sourcesState: DataState = DataState.Loading,
    val sourcesList: List<DropdownItem> = emptyList(),

    val devicesState: DataState = DataState.Loading,
    val devicesList: List<DeviceType> = emptyList(),

    val deviceAssignments: List<DropdownItem> = listOf(
        DropdownItem(label = "ALL", value = ""),
        DropdownItem(label = "Assigned Devices", value = "NOT_NULL"),
        DropdownItem(label = "UnAssigned Devices", value = "IS_NULL")
    )
)