package com.example.weatec.features.devices.data

import android.content.Context
import androidx.datastore.core.IOException
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.auth.data.api.AuthService
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.domain.repository.AuthRepository
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.api.DeviceService
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.devices.data.api.toQueryMap
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException


class DeviceRepositoryImpl(
    private val context: Context,
    private val deviceService: DeviceService
) : DeviceRepository, BaseRepository(context = context) {

    override suspend fun getAllDevices(params: GetDevicesRequest): Result<PaginationResponse<List<Device>>> {
        return getResult(
            apiCall = { deviceService.getAllDevices(params.toQueryMap()) },
            mapper = { it.data }
        )

    }
}