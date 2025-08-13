package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.data.api.ProcessedLocalIncidentReport
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetProcessedLocalIncidentsReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<ProcessedLocalIncidentReport> {
        return repository.getProcessedLocalIncidentReport(request)
    }
}