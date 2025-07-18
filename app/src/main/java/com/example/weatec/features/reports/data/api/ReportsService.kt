package com.example.weatec.features.reports.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.reports.data.ReportData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ReportsService {

    @GET(EndPoint.REPORTS)
    suspend fun getReportTypes(): Response<ApiResponse<List<ReportType>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getReports(@Body body: GetReportRequest): Response<ApiResponse<List<ReportData>>>

    @POST(EndPoint.REPORT_DATA)
    suspend fun getScoreAdjReport(@Body body: GetReportRequest): Response<ApiResponse<PaginationResponse<List<Incident>>>>

    private object EndPoint {
        const val REPORTS = "reports"
        const val REPORT_DATA = "reports/report_data"
    }
}