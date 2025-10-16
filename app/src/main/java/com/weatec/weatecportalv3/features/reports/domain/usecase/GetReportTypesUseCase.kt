package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.ReportType
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetReportTypesUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(): Result<List<ReportType>> {
        return repository.getReportTypes()
    }
}