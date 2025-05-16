package com.example.weatec.features.devices.presentation.devices_list

import android.R.attr.name
import android.text.TextUtils.isEmpty
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.features.devices.domain.use_case.GetDevicePlatformsUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.example.weatec.features.devices.domain.use_case.GetDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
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
        viewModelScope.launch {
            delay(100)
            getDeviceSources()
            getDevicePlatforms()
        }
    }

    var showLoader =  mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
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
            _uiEvent.emit(DefaultUiEvent.Loading)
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
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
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
            _uiEvent.emit(DefaultUiEvent.Loading)
            getDeviceSourcesUseCase.invoke().onSuccess {
                println(it)
                _deviceSources.value = it
                _selectedFilters.value.deviceSource = it.first()
                _selectedFilters.value.deviceAssignment = if (deviceAssignments.size > 1) deviceAssignments[1] else null
                getDevices()
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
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
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    val deviceAssignments: List<DropdownItem> = listOf(
        DropdownItem(label = "ALL", value = ""),
        DropdownItem(label = "Assigned Devices", value = "NOT_NULL"),
        DropdownItem(label = "UnAssigned Devices", value = "IS_NULL")
    )

}


