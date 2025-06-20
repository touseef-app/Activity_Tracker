package com.example.weatec.features.devices.presentation.user_devices

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.domain.use_case.DeleteDeviceUseCase
import com.example.weatec.features.devices.domain.use_case.GetUserDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UserDevicesListViewModel @Inject constructor(
    private val getUserDevicesUseCase: GetUserDevicesUseCase,
    private val deleteDeviceUseCase: DeleteDeviceUseCase,
) : ViewModel() {
    var showLoader =  mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices

    fun getUserDevices(userId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            Log.e("MainClass","emit(DefaultUiEvent.Loading)")
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUserDevicesUseCase.invoke(userId = userId).onSuccess { result ->
                Log.e("MainClass","emit(DefaultUiEvent.Success)")
                _devices.value = result
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                Log.e("MainClass","emit(DefaultUiEvent.Error)")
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