package com.example.weatec.features.devices.presentation.devices_list

import android.util.Log
import android.util.Log.e
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.util.CoilUtils.result
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.presentation.LoginUiEvent
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.devices.domain.use_case.GetDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DevicesListViewModel @Inject constructor(
    private val getDevicesUseCase: GetDevicesUseCase,
) : ViewModel() {

    init {
//        getDevices()
    }

    private val _uiEvent = MutableSharedFlow<DeviceListUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices


    private val _selectedFilters = mutableStateOf(DeviceListFilters())
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: DeviceListFilters) {
        _selectedFilters.value = newFilters
    }

    fun getDevices() {
        viewModelScope.launch {
            _uiEvent.emit(DeviceListUiEvent.Loading)
            getDevicesUseCase.invoke(GetDevicesRequest())
                .onSuccess { result ->
                    _devices.value = result.data ?: emptyList()
                    println("Devices_Api " + result.currentPage.toString())
                    println("Devices_Api " + result.totalPages.toString())
                    _uiEvent.emit(DeviceListUiEvent.Success)
                }.onFailure { error ->
                    _uiEvent.emit(DeviceListUiEvent.Error(error.message.toString()))
                }
        }
    }

}

sealed class DeviceListUiEvent {
    data object Loading : DeviceListUiEvent()
    data object Success : DeviceListUiEvent()
    data class Error(val message: String) : DeviceListUiEvent()
}
