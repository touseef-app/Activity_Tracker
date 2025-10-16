package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedLocalIncidentReport
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetProcessedLocalIncidentsReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<ProcessedLocalIncidentReport> {
        return repository.getProcessedLocalIncidentReport(request)
    }
}