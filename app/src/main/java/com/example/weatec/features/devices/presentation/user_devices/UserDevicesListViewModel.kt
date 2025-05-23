package com.example.weatec.features.devices.presentation.user_devices

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.domain.use_case.GetFilteredDevicesUseCase
import com.example.weatec.features.devices.domain.use_case.GetUserDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UserDevicesListViewModel @Inject constructor(
    private val getUserDevicesUseCase: GetUserDevicesUseCase,
) : ViewModel() {

    private var _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices

    fun getUserDevices(userId: Int) {
//        setDevicesState(DataState.Loading, emptyList())
        viewModelScope.launch(Dispatchers.IO) {
            getUserDevicesUseCase.invoke(userId = userId).onSuccess { result ->
                _devices.value = result
                println("asdsd")
            }.onFailure {
                println(it.message)
//                setDevicesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
}