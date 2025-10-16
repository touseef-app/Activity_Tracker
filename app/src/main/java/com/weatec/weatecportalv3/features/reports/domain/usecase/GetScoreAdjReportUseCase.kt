package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetScoreAdjReportUseCase(private val repository: ReportsRepository) {
    suspend operator fun invoke(request: DetailedReportRequest): Result<PaginationResponse<List<Incident>>> {
        return repository.getScoreAdjReport(request)
    }
}