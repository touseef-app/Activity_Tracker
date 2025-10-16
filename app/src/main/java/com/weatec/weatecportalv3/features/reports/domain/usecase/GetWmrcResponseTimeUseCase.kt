package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.WmrcTimeData
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetWmrcResponseTimeUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<List<WmrcTimeData>> {
        return repository.getWmrcResponseTimeReport(request)
    }
}