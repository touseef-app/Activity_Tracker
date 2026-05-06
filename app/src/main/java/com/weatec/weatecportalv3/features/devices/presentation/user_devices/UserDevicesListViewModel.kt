package com.weatec.weatecportalv3.features.devices.presentation.user_devices

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.api.GetDevicesRequest
import com.weatec.weatecportalv3.features.devices.domain.use_case.DeleteDeviceUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetFilteredDevicesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetUserDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UserDevicesListViewModel @Inject constructor(
    private val getUserDevicesUseCase: GetUserDevicesUseCase,
    private val getFilteredDevicesUseCase: GetFilteredDevicesUseCase,
    private val deleteDeviceUseCase: DeleteDeviceUseCase,
) : ViewModel() {
    var showLoader =  mutableStateOf(true)

    var currentPage: Int = 1
    var totalPages: Int = 1
    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices

    fun loadNextPage(userId: Int) {
        if (PermissionsManager.canViewModule(Module.Devices.List) && currentPage < totalPages && !showLoader.value) {
            currentPage += 1
            getPaginatedDevices(userId)
        }
    }

    fun loadDevices(userId: Int) {
        if (PermissionsManager.canViewModule(Module.Devices.List)){
            getPaginatedDevices(userId)
        } else {
            getUserDevices(userId)
        }
    }

    private fun getPaginatedDevices(userId: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getFilteredDevicesUseCase.invoke(
                GetDevicesRequest(
                    assignment = userId.toString(),
                    currentPage = currentPage,
                    status = "Y"
                )
            ).onSuccess { result ->
                _devices.value += (result.data ?: emptyList())
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message ?: "Unable to load devices"))
            }
        }
    }

    private fun getUserDevices(userId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUserDevicesUseCase.invoke(userId = userId).onSuccess { result ->
                _devices.value = result
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Unable to load contacts"))
            }
        }
    }


    fun deleteDevice(deviceId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteDeviceUseCase.invoke(deviceId = deviceId).onSuccess { result ->
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Device deleted successfully."))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Unable to delete device."))
            }
        }
    }
}