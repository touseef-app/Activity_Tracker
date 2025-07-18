package com.example.weatec.features.settings.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.api.AppsService
import com.example.weatec.features.incidents.data.api.IncidentService
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.data.RefLevel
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

    @GET(EndPoint.GET_REF_LEVEL)
    suspend fun getRefLevel(@Path("level") level: String): Response<ApiResponse<List<RefLevel>>>

    @POST(EndPoint.UPDATE_REF_LEVEL)
    suspend fun updateRefLevel(@Path("level") level: String, @Body body: RefLevel): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_REF_CATEGORY_LEVEL)
    suspend fun getRefCategoryLevel(@Path("category") level: String): Response<ApiResponse<List<RefCategoryLevel>>>

    @POST(EndPoint.UPDATE_REF_CATEGORY_LEVEL)
    suspend fun updateRefCategoryLevel(@Path("category") level: String, @Body body: RefCategoryLevel): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_CATEGORY_LEVELS)
    suspend fun getCategoryLevels(): Response<ApiResponse<List<RefCategoryLevel>>>

    @GET(EndPoint.GET_REF_LEVELS)
    suspend fun getRefLevels(): Response<ApiResponse<List<RefLevel>>>

    private object EndPoint {
        const val GET_SETTINGS_LIST = "settings/filter"
        const val GET_UNACCEPTABLE_INCIDENT_SETTING = "settings/84"
        const val GET_EMAIL_SETTING = "settings/{app_id}"
        const val GET_MODULES = "settings/modules"
        const val GET_TYPES = "settings/types"
        const val GET_REF_LEVEL = "ref_levels/{level}"
        const val UPDATE_REF_LEVEL = "ref_levels/{level}"
        const val GET_REF_LEVELS = "ref_levels?pagination=false&sort=level_cd"
        const val GET_REF_CATEGORY_LEVEL = "category_levels/{category}"
        const val UPDATE_REF_CATEGORY_LEVEL = "category_levels/{category}"
        const val GET_CATEGORY_LEVELS = "category_levels?pagination=false&sort=category_level_cd"
    }
}