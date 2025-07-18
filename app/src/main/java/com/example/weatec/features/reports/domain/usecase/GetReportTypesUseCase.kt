package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetReportTypesUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(): Result<List<ReportType>> {
        return repository.getReportTypes()
    }
}