package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetIncidentAnalysisReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<List<ReportData>> {
        return repository.getIncidentAnalysisReport(request)
    }
}