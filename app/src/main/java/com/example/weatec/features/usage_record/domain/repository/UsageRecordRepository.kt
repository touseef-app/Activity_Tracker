package com.example.weatec.features.usage_record.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceType
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.data.api.GetRecordsRequest


interface UsageRecordRepository {

    suspend fun getRecords(params: GetRecordsRequest):Result<PaginationResponse<List<UsageRecord>>>

    suspend fun getFilterUsers():Result<List<User>>
//
//    suspend fun getDevicePlatforms():Result<List<DropdownItem>>
//
//    suspend fun getDeviceTypes():Result<List<DeviceType>>
//
//    suspend fun getDeviceDetails(deviceId: String):Result<List<Device>>
}