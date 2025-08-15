package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetAppListReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: DetailedReportRequest): Result<PaginationResponse<List<App>>> {
        return repository.getAppListReport(request)
    }
}