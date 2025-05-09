package com.example.weatec.features.devices.presentation.devices_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DevicesListFilters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DevicesListViewModel @Inject constructor(
): ViewModel() {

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
