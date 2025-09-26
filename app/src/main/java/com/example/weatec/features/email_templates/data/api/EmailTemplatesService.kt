package com.example.weatec.features.email_templates.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringResponse
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.incidents.data.api.IncidentService
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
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

    companion object EndPoint {
        const val GET_EMAIL_TEMPLATES = "email_templates"
        const val DELETE_EMAIL_TEMPLATE = "email_templates/{id}"
    }
}