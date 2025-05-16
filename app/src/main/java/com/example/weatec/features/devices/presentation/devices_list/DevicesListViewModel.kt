package com.example.weatec.features.devices.presentation.devices_list

import android.R.attr.name
import android.text.TextUtils.isEmpty
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.features.devices.domain.use_case.GetDevicePlatformsUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.example.weatec.features.devices.domain.use_case.GetDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DevicesListViewModel @Inject constructor(
    private val getDevicesUseCase: GetDevicesUseCase,
    private val getDeviceSourcesUseCase: GetDeviceSourcesUseCase,
    private val getDevicePlatformsUseCase: GetDevicePlatformsUseCase,
) : ViewModel() {

    init {
        getDeviceSources()
        getDevicePlatforms()
    }

    private val _uiEvent = MutableSharedFlow<DeviceListUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices


    private var _selectedFilters = mutableStateOf(DeviceListFilters())
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: DeviceListFilters) {
        _selectedFilters.value = newFilters
        _devices.value = emptyList()
        resetList()
    }

    var currentPage: Int = 1
    var totalPages: Int = 1

    fun getDevices() {
        viewModelScope.launch {
            _uiEvent.emit(DeviceListUiEvent.Loading)
            getDevicesUseCase.invoke(
                GetDevicesRequest(
                    platform = if (_selectedFilters.value.devicePlatform != null) _selectedFilters.value.devicePlatform?.value else null,
                    source = if (_selectedFilters.value.deviceSource != null) _selectedFilters.value.deviceSource?.value else null,
                    assignment = if (_selectedFilters.value.deviceAssignment != null)  _selectedFilters.value.deviceAssignment?.value else null,
                    name = if (_selectedFilters.value.deviceName != null) "like:" + _selectedFilters.value.deviceName else null,
                    currentPage = currentPage
                )
            ).onSuccess { result ->
                _devices.value = _devices.value + (result.data ?: emptyList())
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DeviceListUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DeviceListUiEvent.Error(error.message.toString()))
            }
        }
    }

    fun loadNextPage() {
        if (currentPage + 1 < totalPages) {
            currentPage += 1
            getDevices()
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getDevices()
    }

    private var _deviceSources = mutableStateOf<List<DropdownItem>>(emptyList())
    val deviceSources: State<List<DropdownItem>> = _deviceSources

    fun getDeviceSources() {
        viewModelScope.launch {
            getDeviceSourcesUseCase.invoke().onSuccess {
                println(it)
                _deviceSources.value = it
                _selectedFilters.value.deviceSource = it.first()
                _selectedFilters.value.deviceAssignment = if (deviceAssignments.size > 1) deviceAssignments[1] else null
                getDevices()
            }.onFailure {
                println(it.message)
                _uiEvent.emit(DeviceListUiEvent.Error(it.message.toString()))
            }
        }
    }

    private var _devicePlatforms = mutableStateOf<List<DropdownItem>>(emptyList())
    val devicePlatforms: State<List<DropdownItem>> = _devicePlatforms

    fun getDevicePlatforms() {
        viewModelScope.launch {
            getDevicePlatformsUseCase.invoke().onSuccess {
                _devicePlatforms.value = it
            }.onFailure {
                println(it.message)
                _uiEvent.emit(DeviceListUiEvent.Error(it.message.toString()))
            }
        }
    }

    val deviceAssignments: List<DropdownItem> = listOf(
        DropdownItem(label = "ALL", value = ""),
        DropdownItem(label = "Assigned Devices", value = "NOT_NULL"),
        DropdownItem(label = "UnAssigned Devices", value = "IS_NULL")
    )

}

sealed class DeviceListUiEvent {
    data object Loading : DeviceListUiEvent()
    data object Success : DeviceListUiEvent()
    data class Error(val message: String) : DeviceListUiEvent()
}
