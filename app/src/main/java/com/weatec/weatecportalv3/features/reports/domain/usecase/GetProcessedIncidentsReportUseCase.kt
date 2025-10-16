package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedIncidentReport
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetProcessedIncidentsReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<List<ProcessedIncidentReport>> {
        return repository.getProcessedIncidentReport(request)
    }
}