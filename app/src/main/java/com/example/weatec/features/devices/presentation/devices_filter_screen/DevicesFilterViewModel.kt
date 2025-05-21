package com.example.weatec.features.devices.presentation.devices_filter_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.User
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.domain.use_case.GetAllDevicesUseCase
import com.example.weatec.features.devices.domain.use_case.GetDevicePlatformsUseCase
import com.example.weatec.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.example.weatec.features.devices.domain.use_case.GetUserDevicesUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetFilterUsersUseCase
import com.example.weatec.features.usage_record.presentation.UsageRecordFilterScreen.UsageRecordFilterState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.invoke

@HiltViewModel
class DevicesFilterViewModel @Inject constructor(
    private val getDeviceSourcesUseCase: GetDeviceSourcesUseCase,
    private val getDevicePlatformsUseCase: GetDevicePlatformsUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(DevicesFilterState())
    val filtersState = _filtersState.asStateFlow()

    init {
        getDeviceSources()
        getDevicePlatforms()
    }


    fun getDeviceSources() {
        setSourcesState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getDeviceSourcesUseCase.invoke().onSuccess {
                setSourcesState(DataState.Success, it)
            }.onFailure {
                setSourcesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    fun getDevicePlatforms() {
        setPlatformsState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getDevicePlatformsUseCase.invoke().onSuccess {
                setPlatformsState(DataState.Success, it)
            }.onFailure {
                setPlatformsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun setPlatformsState(state: DataState, data: List<DropdownItem>) {
        _filtersState.update {
            it.copy(platformsState = state, platformsList = data)
        }
    }

    private fun setSourcesState(state: DataState, data: List<DropdownItem>) {
        _filtersState.update {
            it.copy(sourcesState = state, sourcesList = data)
        }
    }

}

data class DevicesFilterState(

    val platformsState: DataState = DataState.Loading,
    val platformsList: List<DropdownItem> = emptyList(),

    val sourcesState: DataState = DataState.Loading,
    val sourcesList: List<DropdownItem> = emptyList(),

    val deviceAssignments: List<DropdownItem> = listOf(
        DropdownItem(label = "ALL", value = ""),
        DropdownItem(label = "Assigned Devices", value = "NOT_NULL"),
        DropdownItem(label = "UnAssigned Devices", value = "IS_NULL")
    )
)