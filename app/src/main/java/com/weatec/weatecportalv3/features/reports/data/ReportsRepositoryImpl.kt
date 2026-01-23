package com.weatec.weatecportalv3.features.reports.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.CommentRequestData
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.IncidentCountWmrcGroupData
import com.weatec.weatecportalv3.features.reports.data.api.OpenIncidentsWmrctData
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedIncidentReport
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedLocalIncidentReport
import com.weatec.weatecportalv3.features.reports.data.api.ReportType
import com.weatec.weatecportalv3.features.reports.data.api.ReportsService
import com.weatec.weatecportalv3.features.reports.data.api.UpdateContactNotificationRequest
import com.weatec.weatecportalv3.features.reports.data.api.UserWithDevices
import com.weatec.weatecportalv3.features.reports.data.api.WmrcAvgResponseTimeData
import com.weatec.weatecportalv3.features.reports.data.api.WmrcTimeData
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import java.io.File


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

    override suspend fun getIncidentAnalysisReport(request: BasicReportRequest): Result<List<ReportData>> {
        return getResult(
            apiCall = { service.getIncidentAnalysisReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getScoreAdjReport(request: DetailedReportRequest): Result<PaginationResponse<List<Incident>>> {
        return getResult(
            apiCall = { service.getScoreAdjReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getWmrcResponseTimeReport(request: BasicReportRequest): Result<List<WmrcTimeData>> {
        return getResult(
            apiCall = { service.getWmrcResponseTimeReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getUsersWithDevices(request: DetailedReportRequest): Result<List<UserWithDevices>> {
        return getResult(
            apiCall = { service.getUsersWithDevices(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getReviewsByCongregation(request: DetailedReportRequest): Result<PaginationResponse<List<ReviewedIncident>>> {
        return getResult(
            apiCall = { service.getReviewsByCongregation(request) },
            mapper = { it.data }
        )
    }

    override suspend fun exportCsv(request: DetailedReportRequest): Result<ResponseBody> {
        return try {
            val response = service.exportCsv(request)
            if (response.isSuccessful) {
                response.body()?.let { body ->
                    Result.success(body)
                } ?: Result.failure(Exception("Empty CSV body"))
            } else {
                Result.failure(Exception("Export failed: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProcessedIncidentReport(request: BasicReportRequest): Result<List<ProcessedIncidentReport>> {
        return getResult(
            apiCall = { service.getProcessedIncidentsReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getProcessedLocalIncidentReport(request: BasicReportRequest): Result<ProcessedLocalIncidentReport> {
        return getResult(
            apiCall = { service.getProcessedLocalIncidentsReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getCurrentOrNewUserReport(request: DetailedReportRequest): Result<PaginationResponse<List<CurrentUserReportData>>> {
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

    override suspend fun getSystemReport(request: BasicReportRequest): Result<List<SystemReportData>> {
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

    override suspend fun getAltIncidentContactsPaginated(
        order: String?,
        export: String?, page: Int, perPage: Int
    ): Result<PaginationResponse<List<Contact>>> {
        return getResult(
            apiCall = { service.getAltIncidentContactsPaginated(order, true, export, page = page, perPage = perPage ) },
            mapper = { it.data }
        )
    }

    override suspend fun exportAltIncidentContacts(
        order: String?,
    ): Result<ResponseBody> {
        return try {
            val response = service.exportAltIncidentContacts(order, false, "Y" )
            if (response.isSuccessful) {
                response.body()?.let { body ->
                    Result.success(body)
                } ?: Result.failure(Exception("Empty CSV body"))
            } else {
                Result.failure(Exception("Export failed: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateContactNotification(request: UpdateContactNotificationRequest): Result<String> {
        return getResult(
            apiCall = { service.updateContactAlternateNotification(request) },
            mapper = { it.message }
        )
    }

    override suspend fun getSpecificAppUserReport(request: BasicReportRequest): Result<SpecificAppUserReportData> {
        return getResult(
            apiCall = { service.getSpecificAppUserReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getAppListReport(request: DetailedReportRequest): Result<PaginationResponse<List<App>>> {
        return getResult(
            apiCall = { service.getAppListReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getUrlsVsIncidentsReport(request: BasicReportRequest): Result<ReportData> {
        return getResult(
            apiCall = { service.getUrlsVsIncidentsReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getWmrcAvgResponseTimeReport(request: BasicReportRequest): Result<PaginationResponse<List<WmrcAvgResponseTimeData>>> {
        return getResult(
            apiCall = { service.getWmrcAvgResponseTimeReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getCommentRequestReport(request: BasicReportRequest): Result<PaginationResponse<List<CommentRequestData>>> {
        return getResult(
            apiCall = { service.getCommentRequestReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getOpenIncidentsPerWmrcReport(request: BasicReportRequest): Result<PaginationResponse<List<OpenIncidentsWmrctData>>> {
        return getResult(
            apiCall = { service.getOpenIncidentsPerWmrcReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getIncidentCountWmrcGroupReport(request: BasicReportRequest): Result<PaginationResponse<List<IncidentCountWmrcGroupData>>> {
        return getResult(
            apiCall = { service.getIncidentCountWmrcGroupReport(request) },
            mapper = { it.data }
        )
    }

    override suspend fun sendEmail(
        file: File,
        email: String,
        reportTitle: String
    ): Result<String> {
        // File as binary
        val requestBody = file.asRequestBody("application/pdf".toMediaType())

        val filePart = MultipartBody.Part.createFormData(
            "file",
            file.name,
            requestBody
        )

        val emailBody = email.trim()
            .toRequestBody("text/plain".toMediaType())

        val reportTitleBody = reportTitle
            .toRequestBody("text/plain".toMediaType())
        return getResult(
            apiCall = { service.sendEmail(filePart, emailBody, reportTitleBody) },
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
        return input.replace(Regex("([a-z0-9])([A-Z])"), "$1_$2")   // handles normal lower→upper transitions
            .replace(Regex("([A-Z]+)([A-Z][a-z])"), "$1_$2") // handles acronym→word transitions (WMRCGroup → WMRC_Group)
            .lowercase()
    }

}