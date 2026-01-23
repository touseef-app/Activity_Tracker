package com.weatec.weatecportalv3.features.reports.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.reports.data.ReportData
import com.weatec.weatecportalv3.features.reports.data.ReviewedIncident
import com.weatec.weatecportalv3.features.reports.data.SpecificAppUserReportData
import com.weatec.weatecportalv3.features.reports.data.SystemReportData
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ReportsService {

    @GET(EndPoint.REPORTS)
    suspend fun getReportTypes(): Response<ApiResponse<List<ReportType>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getIncidentAnalysisReport(@Body body: BasicReportRequest): Response<ApiResponse<List<ReportData>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getScoreAdjReport(@Body body: DetailedReportRequest): Response<ApiResponse<PaginationResponse<List<Incident>>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getWmrcResponseTimeReport(@Body body: BasicReportRequest): Response<ApiResponse<List<WmrcTimeData>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getUsersWithDevices(@Body body: DetailedReportRequest): Response<ApiResponse<List<UserWithDevices>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getReviewsByCongregation(@Body body: DetailedReportRequest): Response<ApiResponse<PaginationResponse<List<ReviewedIncident>>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun exportCsv(@Body body: DetailedReportRequest): Response<ResponseBody>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getProcessedIncidentsReport(@Body body: BasicReportRequest): Response<ApiResponse<List<ProcessedIncidentReport>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getProcessedLocalIncidentsReport(@Body body: BasicReportRequest): Response<ApiResponse<ProcessedLocalIncidentReport>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getCurrentOrNewUserReport(@Body body: DetailedReportRequest): Response<ApiResponse<PaginationResponse<List<User>>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getSystemReport(@Body body: BasicReportRequest): Response<ApiResponse<List<SystemReportData>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getSpecificAppUserReport(@Body body: BasicReportRequest): Response<ApiResponse<SpecificAppUserReportData>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getAppListReport(@Body body: DetailedReportRequest): Response<ApiResponse<PaginationResponse<List<App>>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getUrlsVsIncidentsReport(@Body body: BasicReportRequest): Response<ApiResponse<ReportData>>

    @GET(EndPoint.CONTACTS)
    suspend fun getAltIncidentContacts(
        @Query("order") order: String? = null,
        @Query("pagination") pagination: Boolean = false,
        @Query("export") export: String? = null,
        ): Response<ApiResponse<List<Contact>>>

    @GET(EndPoint.CONTACTS)
    suspend fun getAltIncidentContactsPaginated(
        @Query("order") order: String? = null,
        @Query("pagination") pagination: Boolean = true,
        @Query("export") export: String? = null,
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        ): Response<ApiResponse<PaginationResponse<List<Contact>>>>

    @GET(EndPoint.CONTACTS)
    suspend fun exportAltIncidentContacts(
        @Query("order") order: String? = null,
        @Query("pagination") pagination: Boolean = true,
        @Query("export") export: String? = null,
        ): Response<ResponseBody>

    @POST(EndPoint.UPDATE_CONTACT_ALTERNATE_NOTIFICATION)
    suspend fun updateContactAlternateNotification(
        @Body body: UpdateContactNotificationRequest): Response<ApiResponse<NoData>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getWmrcAvgResponseTimeReport(@Body body: BasicReportRequest): Response<ApiResponse<PaginationResponse<List<WmrcAvgResponseTimeData>>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getCommentRequestReport(@Body body: BasicReportRequest): Response<ApiResponse<PaginationResponse<List<CommentRequestData>>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getOpenIncidentsPerWmrcReport(@Body body: BasicReportRequest): Response<ApiResponse<PaginationResponse<List<OpenIncidentsWmrctData>>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getIncidentCountWmrcGroupReport(@Body body: BasicReportRequest): Response<ApiResponse<PaginationResponse<List<IncidentCountWmrcGroupData>>>>

    @Multipart
    @POST(EndPoint.EMAIL_REPORT)
    suspend fun sendEmail(
        @Part file: MultipartBody.Part,
        @Part("email") email: RequestBody,
        @Part("report_title") reportTitle: RequestBody): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val REPORTS = "reports"
        const val EMAIL_REPORT = "reports/email_report"
        const val REPORT_DATA = "reports/report_data"
        const val CONTACTS = "contacts"
        const val UPDATE_CONTACT_ALTERNATE_NOTIFICATION = "contacts/update_contact_alternate_notification"
    }
}