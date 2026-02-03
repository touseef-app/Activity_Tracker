package com.weatec.weatecportalv3.features.incidents.presentation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceTypesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommonDataViewModel @Inject constructor(
    private val getDeviceTypesUSeCase: GetDeviceTypesUseCase,
) : ViewModel() {

    private var _devicesList = mutableStateOf<List<DeviceType>>(emptyList())
    val devicesList: MutableState<List<DeviceType>> = _devicesList

    init {
        getDeviceTypes()
    }

    private fun getDeviceTypes() {
        viewModelScope.launch {
            getDeviceTypesUSeCase.invoke().onSuccess {
                _devicesList.value = it
            }.onFailure { }
        }
    }
}