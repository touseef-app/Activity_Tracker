package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.WmrcAvgResponseTimeData
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetWmrcAvgResponseTimeUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<PaginationResponse<List<WmrcAvgResponseTimeData>>> {
        return repository.getWmrcAvgResponseTimeReport(request)
    }
}