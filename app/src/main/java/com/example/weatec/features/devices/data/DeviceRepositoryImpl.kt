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
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException


class DeviceRepositoryImpl(
    private val context: Context,
    private val deviceService: DeviceService
) : DeviceRepository, BaseRepository(context = context) {

    override suspend fun getAllDevices(): List<Device> {

//        return try {
//            val response = deviceService.getAllDevices()
//            if (response.status == "success") {
//                ApiResource.Success(response.body()?.data ?: emptyList())
//
//            } else {
//                Resource.Error(response.error ?: "Unknown API error")
//            }
//        } catch (e: IOException) {
//            Resource.Error("Network error", e)
//        } catch (e: HttpException) {
//            Resource.Error("HTTP error: ${e.code()}", e)
//        } catch (e: Exception) {
//            Resource.Error("Unexpected error", e)
//        }


        val response = deviceService.getAllDevices()
        return if (response.isSuccessful) {
            response.body()?.data ?: emptyList()
        } else {
            emptyList() // or throw an exception depending on your error handling strategy
        }
    }
}