package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.IncidentCountWmrcGroupData
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetIncidentCountWmrcGroupUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<List<IncidentCountWmrcGroupData>> {
        return repository.getIncidentCountWmrcGroupReport(request)
    }
}