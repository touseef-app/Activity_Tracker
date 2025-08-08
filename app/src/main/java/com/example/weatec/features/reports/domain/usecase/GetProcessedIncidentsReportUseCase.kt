package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.data.api.ProcessedIncidentReport
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetProcessedIncidentsReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<List<ProcessedIncidentReport>> {
        return repository.getProcessedIncidentReport(request)
    }
}