package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetIncidentAnalysisReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: GetReportRequest): Result<List<ReportData>> {
        return repository.getIncidentAnalysisReport(request)
    }
}