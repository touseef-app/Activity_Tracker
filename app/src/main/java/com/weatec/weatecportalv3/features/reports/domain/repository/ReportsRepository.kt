package com.weatec.weatecportalv3.features.reports.domain.repository

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.reports.data.CurrentUserReportData
import com.weatec.weatecportalv3.features.reports.data.ReportData
import com.weatec.weatecportalv3.features.reports.data.ReviewedIncident
import com.weatec.weatecportalv3.features.reports.data.SpecificAppUserReportData
import com.weatec.weatecportalv3.features.reports.data.SystemReportData
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.CommentRequestData
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.IncidentCountWmrcGroupData
import com.weatec.weatecportalv3.features.reports.data.api.OpenIncidentsWmrctData
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedIncidentReport
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedLocalIncidentReport
import com.weatec.weatecportalv3.features.reports.data.api.ReportType
import com.weatec.weatecportalv3.features.reports.data.api.UpdateContactNotificationRequest
import com.weatec.weatecportalv3.features.reports.data.api.UserWithDevices
import com.weatec.weatecportalv3.features.reports.data.api.WmrcAvgResponseTimeData
import com.weatec.weatecportalv3.features.reports.data.api.WmrcTimeData
import okhttp3.ResponseBody
import java.io.File

interface ReportsRepository {

    suspend fun getReportTypes(): Result<List<ReportType>>

    suspend fun getIncidentAnalysisReport(request: BasicReportRequest): Result<List<ReportData>>

    suspend fun getScoreAdjReport(request: DetailedReportRequest): Result<PaginationResponse<List<Incident>>>

    suspend fun getWmrcResponseTimeReport(request: BasicReportRequest): Result<List<WmrcTimeData>>

    suspend fun getUsersWithDevices(request: DetailedReportRequest): Result<List<UserWithDevices>>

    suspend fun getReviewsByCongregation(request: DetailedReportRequest): Result<PaginationResponse<List<ReviewedIncident>>>

    suspend fun exportCsv(request: DetailedReportRequest): Result<ResponseBody>

    suspend fun getProcessedIncidentReport(request: BasicReportRequest): Result<List<ProcessedIncidentReport>>

    suspend fun getProcessedLocalIncidentReport(request: BasicReportRequest): Result<ProcessedLocalIncidentReport>

    suspend fun getCurrentOrNewUserReport(request: DetailedReportRequest): Result<PaginationResponse<List<CurrentUserReportData>>>

    suspend fun getSystemReport(request: BasicReportRequest): Result<List<SystemReportData>>

    suspend fun getAltIncidentContacts(order: String?, pagination: Boolean, export: String?): Result<List<Contact>>

    suspend fun getAltIncidentContactsPaginated(order: String?, export: String?, page: Int, perPage: Int): Result<PaginationResponse<List<Contact>>>

    suspend fun exportAltIncidentContacts(order: String?): Result<ResponseBody>

    suspend fun updateContactNotification(request: UpdateContactNotificationRequest): Result<String>

    suspend fun getSpecificAppUserReport(request: BasicReportRequest): Result<SpecificAppUserReportData>

    suspend fun getAppListReport(request: DetailedReportRequest): Result<PaginationResponse<List<App>>>

    suspend fun getUrlsVsIncidentsReport(request: BasicReportRequest): Result<ReportData>

    suspend fun getWmrcAvgResponseTimeReport(request: BasicReportRequest): Result<PaginationResponse<List<WmrcAvgResponseTimeData>>>

    suspend fun getCommentRequestReport(request: BasicReportRequest): Result<PaginationResponse<List<CommentRequestData>>>

    suspend fun getOpenIncidentsPerWmrcReport(request: BasicReportRequest): Result<PaginationResponse<List<OpenIncidentsWmrctData>>>

    suspend fun getIncidentCountWmrcGroupReport(request: BasicReportRequest): Result<PaginationResponse<List<IncidentCountWmrcGroupData>>>

    suspend fun sendEmail(file: File, email: String, reportTitle: String): Result<String>

}