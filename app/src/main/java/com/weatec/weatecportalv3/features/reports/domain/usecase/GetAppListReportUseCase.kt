package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetAppListReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: DetailedReportRequest): Result<PaginationResponse<List<App>>> {
        return repository.getAppListReport(request)
    }
}