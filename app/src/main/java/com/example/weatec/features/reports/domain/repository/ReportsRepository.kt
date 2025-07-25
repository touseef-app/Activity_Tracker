package com.example.weatec.features.reports.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.reports.data.CurrentUserReportData
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.ReviewedIncident
import com.example.weatec.features.reports.data.SystemReportData
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ProcessedIncidentReport
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.data.api.UpdateContactNotificationRequest
import com.example.weatec.features.reports.data.api.UserWithDevices
import com.example.weatec.features.reports.data.api.WmrcTimeData

interface ReportsRepository {

    suspend fun getReportTypes(): Result<List<ReportType>>

    suspend fun getIncidentAnalysisReport(request: GetReportRequest): Result<List<ReportData>>

    suspend fun getScoreAdjReport(request: GetReportRequest): Result<PaginationResponse<List<Incident>>>

    suspend fun getWmrcResponseTimeReport(request: GetReportRequest): Result<List<WmrcTimeData>>

    suspend fun getUsersWithDevices(request: GetReportRequest): Result<List<UserWithDevices>>

    suspend fun getReviewsByCongregation(request: GetReportRequest): Result<PaginationResponse<List<ReviewedIncident>>>

    suspend fun getProcessedIncidentReport(request: GetReportRequest): Result<List<ProcessedIncidentReport>>

    suspend fun getCurrentOrNewUserReport(request: GetReportRequest): Result<PaginationResponse<List<CurrentUserReportData>>>

    suspend fun getSystemReport(request: GetReportRequest): Result<List<SystemReportData>>

    suspend fun getAltIncidentContacts(order: String?, pagination: Boolean, export: String?): Result<List<Contact>>

    suspend fun updateContactNotification(request: UpdateContactNotificationRequest): Result<String>

}