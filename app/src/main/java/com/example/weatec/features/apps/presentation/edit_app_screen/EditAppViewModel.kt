package com.example.weatec.features.apps.presentation.edit_app_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.apps.data.AppInfo
import com.example.weatec.features.apps.domain.usecase.GetAppsUseCase
import com.example.weatec.features.apps.navigation.EditApp
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.navigation.DeviceDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditAppViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _appInfo = mutableStateOf<AppInfo>(AppInfo())
    val appInfo = _appInfo

    init {
        val details: EditApp = savedStateHandle.toRoute<EditApp>()
        getDetails(details.id)
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
//            getDeviceDetailsUseCase.invoke(id)
//                .onSuccess {
//                    if (it.isNotEmpty()) _device.value = it.first()
//                    _subscriptionReminder.value = _device.value.subscriptionReminder
//                    _deviceType.value = deviceTypes.value.first { it.name == _device.value.deviceTypeName }
//                    _mdmDeviceId.value = _device.value.mdmDeviceId ?: ""
//                    _prevAlarmThreshould.value = _device.value.prevAlarmThreshold.toString()
//                    _alarmThreshould.value = _device.value.alarmThreshold ?: ""
//                    _notes.value = _device.value.notes ?: ""
//                    _ignoreNotes.value = _device.value.ignoreNotes
//                    _uiEvent.emit(DefaultUiEvent.Success)
//                }
//                .onFailure {
//                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
//                }
        }
    }
}