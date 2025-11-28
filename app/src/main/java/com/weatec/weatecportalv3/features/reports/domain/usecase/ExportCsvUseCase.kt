package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository
import okhttp3.ResponseBody

class ExportCsvUseCase(private val repository: ReportsRepository) {
    suspend operator fun invoke(request: DetailedReportRequest): Result<ResponseBody> {
        return repository.exportCsv(request)
    }
}