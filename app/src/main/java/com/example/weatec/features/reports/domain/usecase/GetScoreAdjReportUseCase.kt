package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetScoreAdjReportUseCase(private val repository: ReportsRepository) {
    suspend operator fun invoke(request: DetailedReportRequest): Result<PaginationResponse<List<Incident>>> {
        return repository.getScoreAdjReport(request)
    }
}