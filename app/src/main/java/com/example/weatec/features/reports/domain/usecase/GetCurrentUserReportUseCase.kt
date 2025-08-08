package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.reports.data.CurrentUserReportData
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetCurrentUserReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: DetailedReportRequest): Result<PaginationResponse<List<CurrentUserReportData>>> {
        return repository.getCurrentOrNewUserReport(request)
    }
}