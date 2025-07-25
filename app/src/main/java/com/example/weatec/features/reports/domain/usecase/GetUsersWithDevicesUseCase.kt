package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.UserWithDevices
import com.example.weatec.features.reports.data.api.WmrcTimeData
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetUsersWithDevicesUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: GetReportRequest): Result<List<UserWithDevices>> {
        return repository.getUsersWithDevices(request)
    }
}