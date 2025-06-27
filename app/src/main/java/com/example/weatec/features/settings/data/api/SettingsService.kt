package com.example.weatec.features.settings.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.NewAppEmailSetting
import com.example.weatec.features.settings.data.UnacceptableIncidentSetting
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface SettingsService {

    @GET(EndPoint.GET_UNACCEPTABLE_INCIDENT_SETTING)
    suspend fun getUnacceptableIncidentSetting(): Response<ApiResponse<List<UnacceptableIncidentSetting>>>

    @POST(EndPoint.GET_UNACCEPTABLE_INCIDENT_SETTING)
    suspend fun updateUnacceptableIncidentSetting(@Body body: UnacceptableIncidentSetting): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_NEW_APP_EMAIL_SETTING)
    suspend fun getNewAppEmailSetting(@Path("app_id") id: Int): Response<ApiResponse<List<NewAppEmailSetting>>>

    @POST(EndPoint.GET_NEW_APP_EMAIL_SETTING)
    suspend fun updateNewAppEmailSetting(
        @Path("app_id") id: Int,
        @Body body: NewAppEmailSetting
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_MODULES)
    suspend fun getModules(): Response<ApiResponse<List<String>>>

    @GET(EndPoint.GET_TYPES)
    suspend fun getTypes(): Response<ApiResponse<List<String>>>

    private object EndPoint {
        const val GET_UNACCEPTABLE_INCIDENT_SETTING = "settings/84"
        const val GET_NEW_APP_EMAIL_SETTING = "settings/{app_id}"
        const val GET_MODULES = "settings/modules"
        const val GET_TYPES = "settings/types"
    }
}