package com.example.weatec.features.devices.presentation.devices_list

import android.util.Log
import android.util.Log.e
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.presentation.LoginUiEvent
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.features.devices.data.api.PaginationResponse
import com.example.weatec.features.devices.domain.use_case.GetDevicesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DevicesListViewModel @Inject constructor(
    private val getDevicesUseCase: GetDevicesUseCase,
): ViewModel() {

    init {
        getDevices()
    }

    private var _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices


    private val _selectedFilters = mutableStateOf(DeviceListFilters())
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: DeviceListFilters) {
        _selectedFilters.value = newFilters
    }

    private fun getDevices() {
        viewModelScope.launch {
            getDevicesUseCase.invoke(GetDevicesRequest())
                .collectLatest { result ->
                    when(result) {
                        is ApiResource.Error -> {
//                            updateLoginUiState(LoginUiEvent.ShowError(errorMessage = signInResult.message ?: signInResult.data?.message ?: "Login Failed"))
                        }
                        is ApiResource.Loading -> {
//                            updateLoginUiState(LoginUiEvent.LoadingState)
                        }
                        is ApiResource.Success -> {
                            val response : PaginationResponse<List<Device>>? = result.data?.data
                            _devices.value = response?.data ?:emptyList()
                            println("Devices_Api " + response?.currentPage.toString())
                            println("Devices_Api " + response?.totalPages.toString())
                        }
                    }
                }
        }
    }

}
