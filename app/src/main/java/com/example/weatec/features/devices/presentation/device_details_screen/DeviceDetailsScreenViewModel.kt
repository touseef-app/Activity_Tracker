package com.example.weatec.features.devices.presentation.device_details_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.data.DeviceType
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.domain.use_case.GetDeviceDetailsUseCase
import com.example.weatec.features.devices.domain.use_case.GetDevicePlatformsUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceTypesUseCase
import com.example.weatec.features.devices.domain.use_case.GetDevicesUseCase
import com.example.weatec.features.devices.navigation.DeviceDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class DeviceDetailsScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDeviceDetailsUseCase: GetDeviceDetailsUseCase,
    private val getDeviceTypesUSeCase: GetDeviceTypesUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _device = mutableStateOf<Device>(Device())
    val device = _device

    private var _subscriptionReminder = mutableStateOf(false)
    val subscriptionReminder = _subscriptionReminder

    private var _ignoreNotes = mutableStateOf(false)
    val ignoreNotes = _ignoreNotes

    private var _deviceType = mutableStateOf<DeviceType?>(null)
    val deviceType = _deviceType

    private var _mdmDeviceId = mutableStateOf("")
    val mdmDeviceId = _mdmDeviceId

    private var _prevAlarmThreshould = mutableStateOf("")
    val prevAlarmThreshould = _prevAlarmThreshould

    private var _alarmThreshould = mutableStateOf("")
    val alarmThreshould = _alarmThreshould

    private var _notes = mutableStateOf("")
    val notes = _notes

    init {
        val details: DeviceDetails = savedStateHandle.toRoute<DeviceDetails>()
        viewModelScope.launch {
            getDeviceTypes(details.id)
        }
    }

    private fun getDetails(id: String) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getDeviceDetailsUseCase.invoke(id)
                .onSuccess {
                    if (it.isNotEmpty()) _device.value = it.first()
                    _subscriptionReminder.value = _device.value.subscriptionReminder
                    _deviceType.value = deviceTypes.value.first { it.name == _device.value.type }
                    _mdmDeviceId.value = _device.value.mdmDeviceId ?: ""
                    _prevAlarmThreshould.value = _device.value.prevAlarmThreshold ?: ""
                    _alarmThreshould.value = _device.value.alarmThreshold ?: ""
                    _notes.value = _device.value.notes ?:""
                    _ignoreNotes.value = _device.value.ignoreNotes
                    _uiEvent.emit(DefaultUiEvent.Success)
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    private var _deviceTypes = mutableStateOf<List<DeviceType>>(emptyList())
    val deviceTypes: State<List<DeviceType>> = _deviceTypes

    fun getDeviceTypes(id: String) {
        viewModelScope.launch {
            getDeviceTypesUSeCase.invoke().onSuccess {
                println(it)
                _deviceTypes.value = it
                getDetails(id)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

}

