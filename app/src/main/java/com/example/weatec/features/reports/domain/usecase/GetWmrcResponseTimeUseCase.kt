package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.data.api.WmrcTimeData
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetWmrcResponseTimeUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: BasicReportRequest): Result<List<WmrcTimeData>> {
        return repository.getWmrcResponseTimeReport(request)
    }
}