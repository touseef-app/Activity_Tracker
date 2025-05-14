package com.example.weatec.features.devices.presentation.devices_list

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.features.auth.domain.use_case.SignInUseCase
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DevicesListFilters
import com.example.weatec.features.devices.domain.use_case.GetDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DevicesListViewModel @Inject constructor(
    private val getDevicesUseCase: GetDevicesUseCase,
): ViewModel() {

    init {
        viewModelScope.launch {
           val temp = getDevicesUseCase.invoke()
            Log.d("Device_Api", temp.toString())
        }
    }

    private val _devices = mutableStateOf<List<Device>>(
        listOf(
            Device("Ernest G. Martion", "Online"),
            Device("Ernest G. Martion", "Offline"),
            Device("Ernest G. Martion", "Online"),
            Device("Ernest G. Martion", "Online"),
            Device("Ernest G. Martion", "Offline"),
            Device("Ernest G. Martion", "Online"),
        )
    )
    val devices: State<List<Device>> = _devices


    private val _selectedFilters = mutableStateOf(DevicesListFilters())
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: DevicesListFilters) {
        _selectedFilters.value = newFilters
    }

}
