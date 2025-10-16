package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.UserWithDevices
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetUsersWithDevicesUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: DetailedReportRequest): Result<List<UserWithDevices>> {
        return repository.getUsersWithDevices(request)
    }
}