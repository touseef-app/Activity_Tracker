package com.weatec.weatecportalv3.features.devices.presentation.devices_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceListFilters
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.devices.data.api.GetDevicesRequest
import com.weatec.weatecportalv3.features.devices.domain.use_case.AddDeviceToUserUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetFilteredDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DevicesListViewModel @Inject constructor(
    private val getFilteredDevicesUseCase: GetFilteredDevicesUseCase,
    private val addDeviceToUserUseCase: AddDeviceToUserUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _addDeviceUiEvent = MutableSharedFlow<DefaultUiEvent>()
    val addDeviceUiEvent = _addDeviceUiEvent.asSharedFlow()

    private var _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices

    private var _selectedFilters = mutableStateOf<DeviceListFilters?>(null)
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: DeviceListFilters) {
        _selectedFilters.value = newFilters
        _devices.value = emptyList()
        resetList()
    }

    var currentPage: Int = 1
    var totalPages: Int = 1

    fun getDevices(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            _addDeviceUiEvent.emit(DefaultUiEvent.Loading)
            getFilteredDevicesUseCase.invoke(
                GetDevicesRequest(
                    platform = if (_selectedFilters.value?.devicePlatform != null) _selectedFilters.value?.devicePlatform?.value else null,
                    source = _selectedFilters.value?.deviceSource?.value?.let { "like:$it" },
                    deviceType = if (_selectedFilters.value?.deviceType != null) _selectedFilters.value?.deviceType?.typeId else null,
                    assignment = if (_selectedFilters.value?.deviceAssignment != null) _selectedFilters.value?.deviceAssignment?.value else null,
                    name = if (_selectedFilters.value?.deviceName != null) "like:" + _selectedFilters.value?.deviceName else null,
                    subscriptionName = _selectedFilters.value?.subscriptionName?.let { "like:$it" },
                    subscriptionEmail = _selectedFilters.value?.subscriptionEmail?.let { "like:$it" },
                    deviceId = _selectedFilters.value?.deviceId,
                    globalSearch = _selectedFilters.value?.globalSearch,
                    order = if(_selectedFilters.value?.globalSearch != null) "desc" else "asc",
                    currentPage = page,
                    status = _selectedFilters.value?.deviceStatus
                )
            ).onSuccess { result ->
                _devices.value = _devices.value + (result.data ?: emptyList())
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)
                _addDeviceUiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
                _addDeviceUiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getDevices(currentPage + 1)
        }
    }

    fun presetFilters(deviceSources: List<DropdownItem>, deviceAssignments: List<DropdownItem>) {
        var filters = DeviceListFilters(
            deviceSource = deviceSources.first(),
            deviceAssignment = if (deviceAssignments.size > 1) deviceAssignments[1] else null
        )
        updateFilters(filters)
    }

    fun deviceDeleted(deviceId: Int) {
        _devices.value = _devices.value.filterNot { it.deviceId == deviceId }
    }

    private fun resetList() {
        currentPage = 1
        totalPages = 1
        getDevices(currentPage)
    }

    fun addDeviceToUser(userId: Int, deviceId: Int, categoryNumber: String){
        viewModelScope.launch {
            _addDeviceUiEvent.emit(DefaultUiEvent.Loading)
            addDeviceToUserUseCase.invoke(userId = userId, deviceId = deviceId, categoryNumber = categoryNumber)
                .onSuccess {
                    _addDeviceUiEvent.emit(DefaultUiEvent.SuccessWithMessage(it))
                }.onFailure {
                    _addDeviceUiEvent.emit(DefaultUiEvent.Error(it.message ?: "Unable to add device to user"))
                }
        }
    }

}
enum class DeviceType(val displayName: String, val apiData: String) {
    OTHER_DEVICES("Other Devices", "1"),
    Phone("Phone", "2");
}

