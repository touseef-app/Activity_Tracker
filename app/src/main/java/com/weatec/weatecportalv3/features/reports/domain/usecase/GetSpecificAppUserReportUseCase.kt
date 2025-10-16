package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.SpecificAppUserReportData
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetSpecificAppUserReportUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<SpecificAppUserReportData> {
        return repository.getSpecificAppUserReport(request)
    }
}