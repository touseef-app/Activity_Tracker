package com.example.weatec.features.usage_record.presentation.usage_record_details_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.domain.use_case.GetDeviceDetailsUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceTypesUseCase
import com.example.weatec.features.devices.navigation.DeviceDetails
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.navigation.UsageRecordDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject


@HiltViewModel
class UsageRecordDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {


    private var _record = mutableStateOf(UsageRecord())
    val record = _record

    init {
        val details = savedStateHandle.toRoute<UsageRecordDetails>()
        _record.value = Json.decodeFromString<UsageRecord>(details.record)
    }
}