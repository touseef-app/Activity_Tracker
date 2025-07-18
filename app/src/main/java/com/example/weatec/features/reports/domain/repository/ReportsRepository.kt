package com.example.weatec.features.reports.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ReportType

interface ReportsRepository {

    suspend fun getReportTypes(): Result<List<ReportType>>

    suspend fun getReports(request: GetReportRequest): Result<List<ReportData>>

    suspend fun getScoreAdjReport(request: GetReportRequest): Result<PaginationResponse<List<Incident>>>

}