package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.SpecificAppUserReportData
import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetSpecificAppUserReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<SpecificAppUserReportData> {
        return repository.getSpecificAppUserReport(request)
    }
}