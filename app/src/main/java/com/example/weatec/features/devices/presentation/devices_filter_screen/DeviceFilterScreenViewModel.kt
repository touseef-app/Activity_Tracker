package com.example.weatec.features.devices.presentation.devices_filter_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.domain.use_case.GetDevicePlatformsUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceSourcesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class DeviceFilterScreenViewModel @Inject constructor(
    private val getDeviceSourcesUseCase: GetDeviceSourcesUseCase,
    private val getDevicePlatformsUseCase: GetDevicePlatformsUseCase,
) : ViewModel() {

    init {
        getDeviceSources()
    }

    private var _deviceSources = mutableStateOf<List<DropdownItem>>(emptyList())
    val deviceSources: State<List<DropdownItem>> = _deviceSources

    fun getDeviceSources() {
        viewModelScope.launch {
            getDeviceSourcesUseCase.invoke()
                .onSuccess {
                    println(it)
                    _deviceSources.value = it
                }
                .onFailure {
                    println(it.message)
                }
        }
    }

    private var _devicePlatforms = mutableStateOf<List<DropdownItem>>(emptyList())
    val devicePlatforms: State<List<DropdownItem>> = _devicePlatforms

    fun getDevicePlatforms() {
        viewModelScope.launch {
            getDeviceSourcesUseCase.invoke()
                .onSuccess {
                    _devicePlatforms.value = it
                }
                .onFailure {
                    println(it.message)
                }
        }
    }
}