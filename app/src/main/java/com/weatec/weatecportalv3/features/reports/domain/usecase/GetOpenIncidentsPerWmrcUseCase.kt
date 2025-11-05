package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.OpenIncidentsWmrctData
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetOpenIncidentsPerWmrcUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<List<OpenIncidentsWmrctData>> {
        return repository.getOpenIncidentsPerWmrcReport(request)
    }
}