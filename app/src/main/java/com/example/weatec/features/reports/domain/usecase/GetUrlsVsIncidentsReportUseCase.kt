package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetUrlsVsIncidentsReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<ReportData> {
        return repository.getUrlsVsIncidentsReport(request)
    }
}