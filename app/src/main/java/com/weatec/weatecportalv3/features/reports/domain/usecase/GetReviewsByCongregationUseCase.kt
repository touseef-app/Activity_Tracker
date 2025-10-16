package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.reports.data.ReviewedIncident
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetReviewsByCongregationUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: DetailedReportRequest): Result<PaginationResponse<List<ReviewedIncident>>> {
        return repository.getReviewsByCongregation(request)
    }
}