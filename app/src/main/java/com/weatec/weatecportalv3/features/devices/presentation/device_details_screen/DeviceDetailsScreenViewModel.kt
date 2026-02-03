package com.weatec.weatecportalv3.features.devices.presentation.device_details_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.features.devices.domain.use_case.DeleteDeviceUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceDetailsUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceTypesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.UnAssignDeviceUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.UpdateDeviceUseCase
import com.weatec.weatecportalv3.features.devices.navigation.DeviceDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class DeviceDetailsScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDeviceDetailsUseCase: GetDeviceDetailsUseCase,
    private val getDeviceTypesUSeCase: GetDeviceTypesUseCase,
    private val updateDeviceUseCase: UpdateDeviceUseCase,
    private val unAssignDeviceUseCase: UnAssignDeviceUseCase,
    private val deleteDeviceUseCase: DeleteDeviceUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _device = mutableStateOf<Device>(Device())
    val device = _device

    private var _subscriptionReminder = mutableStateOf(false)
    val subscriptionReminder = _subscriptionReminder

    private var _ignoreNotes = mutableStateOf(false)
    val ignoreNotes = _ignoreNotes

    private var _deviceType = mutableStateOf<DeviceType?>(null)
    val deviceType = _deviceType

    private var _mdmDeviceId = mutableStateOf<String?>(null)
    val mdmDeviceId = _mdmDeviceId

    private var _prevAlarmThreshould = mutableStateOf<String?>(null)
    val prevAlarmThreshould = _prevAlarmThreshould

    private var _alarmThreshould = mutableStateOf<String?>(null)
    val alarmThreshould = _alarmThreshould

    private var _notes = mutableStateOf("")
    val notes = _notes

    val mdmDeviceIdError = mutableStateOf<String?>(null)

    init {
        val details: DeviceDetails = savedStateHandle.toRoute<DeviceDetails>()
        getDeviceTypes(details.id)
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getDeviceDetailsUseCase.invoke(id)
                .onSuccess {
                    if (it.isNotEmpty()) _device.value = it.first()
                    _subscriptionReminder.value = _device.value.subscriptionReminder
                    _deviceType.value = deviceTypes.value.first { it.name == _device.value.deviceTypeName }
                    _mdmDeviceId.value = _device.value.mdmDeviceId ?: ""
                    _prevAlarmThreshould.value = _device.value.prevAlarmThreshold.toString()
                    _alarmThreshould.value = _device.value.alarmThreshold ?: ""
                    _notes.value = _device.value.notes ?: ""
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

    fun getDeviceTypes(id: Int) {
        viewModelScope.launch {
            getDeviceTypesUSeCase.invoke().onSuccess {
                _deviceTypes.value = it
                getDetails(id)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun updateDevice() {
        if (deviceType.value?.name?.contains("mdm", true) == true && mdmDeviceId.value?.isEmpty() == true) {
            mdmDeviceIdError.value = "MDM Device Id is required"
            return
        } else {
            mdmDeviceIdError.value = null
        }
        viewModelScope.launch {
            val updatedModel = device.value/*.toUpdateRequest()*/.copy(
                categoryType = _deviceType.value?.typeId,
                mdmDeviceId = _mdmDeviceId.value,
                alarmThreshold = _alarmThreshould.value ?: "0",
                _ignoreNotes = if (!_ignoreNotes.value) "Y" else "N",
                notes = _notes.value,
                prevAlarmThreshold = _prevAlarmThreshould.value?.toIntOrNull() ?: 0,
                _subscriptionReminder = if (_subscriptionReminder.value) 1 else 0
            )
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateDeviceUseCase.invoke(updatedModel).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Device updated successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun unAssignDevice() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            unAssignDeviceUseCase.invoke(device.value.deviceId ?: -1)
                .onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Device unassigned successfully"))
                    getDetails(device.value.deviceId ?: -1)
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    fun deleteDevice() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteDeviceUseCase.invoke(device.value.deviceId ?: -1)
                .onSuccess {
                    _uiEvent.emit(DefaultUiEvent.RecordDeleted("Device deleted successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

}

