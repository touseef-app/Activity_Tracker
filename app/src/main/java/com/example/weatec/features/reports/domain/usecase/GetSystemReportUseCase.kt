package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.SystemReportData
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetSystemReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: GetReportRequest): Result<List<SystemReportData>> {
        return repository.getSystemReport(request)
    }
}