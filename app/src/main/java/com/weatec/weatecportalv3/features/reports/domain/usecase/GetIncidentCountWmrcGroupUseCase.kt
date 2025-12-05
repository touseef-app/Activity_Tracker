package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.IncidentCountWmrcGroupData
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetIncidentCountWmrcGroupUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<PaginationResponse<List<IncidentCountWmrcGroupData>>> {
        return repository.getIncidentCountWmrcGroupReport(request)
    }
}