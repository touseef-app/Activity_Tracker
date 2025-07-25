package com.example.weatec.features.reports.data

import android.content.Context
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ProcessedIncidentReport
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.data.api.ReportsService
import com.example.weatec.features.reports.data.api.UpdateContactNotificationRequest
import com.example.weatec.features.reports.data.api.UserWithDevices
import com.example.weatec.features.reports.data.api.WmrcTimeData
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

    override suspend fun getIncidentAnalysisReport(request: GetReportRequest): Result<List<ReportData>> {
        return getResult(
            apiCall = { service.getIncidentAnalysisReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getScoreAdjReport(request: GetReportRequest): Result<PaginationResponse<List<Incident>>> {
        return getResult(
            apiCall = { service.getScoreAdjReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getWmrcResponseTimeReport(request: GetReportRequest): Result<List<WmrcTimeData>> {
        return getResult(
            apiCall = { service.getWmrcResponseTimeReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getUsersWithDevices(request: GetReportRequest): Result<List<UserWithDevices>> {
        return getResult(
            apiCall = { service.getUsersWithDevices(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getReviewsByCongregation(request: GetReportRequest): Result<PaginationResponse<List<ReviewedIncident>>> {
        return getResult(
            apiCall = { service.getReviewsByCongregation(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getProcessedIncidentReport(request: GetReportRequest): Result<List<ProcessedIncidentReport>> {
        return getResult(
            apiCall = { service.getProcessedIncidentsReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getCurrentOrNewUserReport(request: GetReportRequest): Result<PaginationResponse<List<CurrentUserReportData>>> {
        return getResult(
            apiCall = { service.getCurrentOrNewUserReport(request) },
            mapper = {
                val result = it.data

                PaginationResponse(
                    currentPage = result.currentPage,
                    totalPages = result.totalPages,
                    data = result.data?.map { user ->
                        CurrentUserReportData(
                            userId = user.userId,
                            name = user.name,
                            email = user.email,
                            companyName = user.companyName,
                            phone = user.phone,
                            userCongregation = user.userCongregation,
                            deviceCount = user.deviceCount,
                            address = user.address,
                            manualDeviceCount = user.manualDeviceCount,
                        )
                    }
                )
            }
        )
    }

    override suspend fun getSystemReport(request: GetReportRequest): Result<List<SystemReportData>> {
        return getResult(
            apiCall = { service.getSystemReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getAltIncidentContacts(
        order: String?,
        pagination: Boolean,
        export: String?
    ): Result<List<Contact>> {
        return getResult(
            apiCall = { service.getAltIncidentContacts(order, pagination, export ) },
            mapper = { it.data }
        )
    }

    override suspend fun updateContactNotification(request: UpdateContactNotificationRequest): Result<String> {
        return getResult(
            apiCall = { service.updateContactAlternateNotification(request) },
            mapper = { it.message }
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