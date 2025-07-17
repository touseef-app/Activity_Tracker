package com.example.weatec.features.settings.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.settings.data.ModuleSetting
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

    @GET(EndPoint.GET_EMAIL_SETTING)
    suspend fun getSettingDetails(@Path("app_id") id: Int): Response<ApiResponse<List<ModuleSetting>>>

    @POST(EndPoint.GET_EMAIL_SETTING)
    suspend fun updateSettingDetails(
        @Path("app_id") id: Int,
        @Body body: ModuleSetting
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_MODULES)
    suspend fun getModules(): Response<ApiResponse<List<String>>>

    @GET(EndPoint.GET_TYPES)
    suspend fun getTypes(): Response<ApiResponse<List<String>>>

    @POST(EndPoint.GET_SETTINGS_LIST)
    suspend fun getSettingList(@Body body: GetSettingsRequest): Response<ApiResponse<PaginationResponse<List<ModuleSetting>>>>

    private object EndPoint {
        const val GET_SETTINGS_LIST = "settings/filter"
        const val GET_UNACCEPTABLE_INCIDENT_SETTING = "settings/84"
        const val GET_EMAIL_SETTING = "settings/{app_id}"
        const val GET_MODULES = "settings/modules"
        const val GET_TYPES = "settings/types"
    }
}