package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.reports.data.ReviewedIncident
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetReviewsByCongregationUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: GetReportRequest): Result<PaginationResponse<List<ReviewedIncident>>> {
        return repository.getReviewsByCongregation(request)
    }
}