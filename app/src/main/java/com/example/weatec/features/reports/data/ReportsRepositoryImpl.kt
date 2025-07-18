package com.example.weatec.features.reports.data

import android.content.Context
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.data.api.ReportsService
import com.example.weatec.features.reports.domain.repository.ReportsRepository


class ReportsRepositoryImpl(
    private val context: Context,
    private val service: ReportsService
) : ReportsRepository, BaseRepository(context = context) {

    override suspend fun getReportTypes(): Result<List<ReportType>> {
        return getResult(
            apiCall = { service.getReportTypes() },
            mapper = {
                getAllowedReportTypes(it.data)
            }
        )
    }

    override suspend fun getReports(request: GetReportRequest): Result<List<ReportData>> {
        return getResult(
            apiCall = { service.getReports(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getScoreAdjReport(request: GetReportRequest): Result<PaginationResponse<List<Incident>>> {
        return getResult(
            apiCall = { service.getScoreAdjReport(request) },
            mapper = { it.data }
        )
    }

    private fun getAllowedReportTypes(
        reportTypes: List<ReportType>
    ): List<ReportType> {
        val capSet = PermissionsManager.permissions.value.map { it.capability }.toSet()

        return reportTypes.filter { report ->
            val requiredCapability = "view_${camelToSnakeCase(report.code ?: "")}"
            capSet.contains(requiredCapability)
        }
    }

    private fun camelToSnakeCase(input: String): String {
        return input.replace(Regex("([a-z])([A-Z]+)"), "$1_$2")
            .lowercase()
    }

}