package com.weatec.weatecportalv3.features.email_templates.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistory
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistoryStats
import com.weatec.weatecportalv3.features.email_templates.data.EmailTemplate
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query


interface EmailTemplatesService {

    @GET(GET_EMAIL_TEMPLATES)
    suspend fun getEmailTemplates(
        @Query("per_page") perPage: Int,
        @Query("page") page: Int,
        @Query("order") order: String = "desc",
    ): Response<ApiResponse<PaginationResponse<List<EmailTemplate>>>>

    @DELETE(EndPoint.DELETE_EMAIL_TEMPLATE)
    suspend fun deleteEmailTemplate(@Path("id") id: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.UPDATE_EMAIL_TEMPLATE)
    suspend fun updateEmailTemplate(@Path("id") id: Int, @Body body: EmailTemplate): Response<ApiResponse<NoData>>

    @POST(EndPoint.CREATE_EMAIL_TEMPLATE)
    suspend fun createEmailTemplate(@Body body: EmailTemplate): Response<ApiResponse<NoData>>

    @POST(GET_EMAIL_HISTORY)
    suspend fun getEmailHistory(
        @Body body: GetEmailHistoryRequest,
    ): Response<ApiResponse<PaginationResponse<List<EmailHistory>>>>

    @GET(GET_EMAIL_HISTORY_STATS)
    suspend fun getEmailHistoryStats(): Response<ApiResponse<EmailHistoryStats>>

    companion object EndPoint {
        const val GET_EMAIL_TEMPLATES = "email_templates"
        const val DELETE_EMAIL_TEMPLATE = "email_templates/{id}"
        const val UPDATE_EMAIL_TEMPLATE = "email_templates/{id}"
        const val CREATE_EMAIL_TEMPLATE = "email_templates"
        const val GET_EMAIL_HISTORY = "email_history/filter"
        const val GET_EMAIL_HISTORY_STATS = "email_history/stats"
    }
}