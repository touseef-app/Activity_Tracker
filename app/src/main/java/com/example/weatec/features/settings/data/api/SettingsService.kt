package com.example.weatec.features.settings.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.settings.data.ScoreAdjustmentFlag
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.data.ModuleSetting
import com.example.weatec.features.settings.data.UnacceptableIncidentSetting
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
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

    @GET(EndPoint.GET_SCORE_ADJUSTMENT_FLAGS)
    suspend fun getScoreAdjustmentFlags(): Response<ApiResponse<List<ScoreAdjustmentFlag>>>

    @GET(EndPoint.GET_SCORE_ADJUSTMENT_REASONS)
    suspend fun getScoreAdjustmentReasons(): Response<ApiResponse<List<ScoreAdjustmentReason>>>

    @POST(EndPoint.CREATE_SCORE_ADJUSTMENT_REASON)
    suspend fun createScoreAdjustmentReason(@Body body: ScoreAdjustmentReason): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_SCORE_ADJUSTMENT_REASON)
    suspend fun getScoreAdjustmentReason(@Path("reason_id") reasonId: Int): Response<ApiResponse<List<ScoreAdjustmentReason>>>

    @DELETE(EndPoint.DELETE_SCORE_ADJUSTMENT_REASON)
    suspend fun deleteScoreAdjustmentReason(@Path("reason_id") reasonId: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.UPDATE_SCORE_ADJUSTMENT_REASON)
    suspend fun updateRScoreAdjustmentReason(@Path("reason_id") reasonId: Int, @Body body: ScoreAdjustmentReason): Response<ApiResponse<NoData>>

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
        const val GET_SCORE_ADJUSTMENT_FLAGS = "score_adjustment_flags?pagination=false"
        const val GET_SCORE_ADJUSTMENT_REASONS = "score_adjustment_reason?pagination=false"
        const val CREATE_SCORE_ADJUSTMENT_REASON = "score_adjustment_reason"
        const val GET_SCORE_ADJUSTMENT_REASON = "score_adjustment_reason/{reason_id}"
        const val UPDATE_SCORE_ADJUSTMENT_REASON = "score_adjustment_reason/{reason_id}"
        const val DELETE_SCORE_ADJUSTMENT_REASON = "score_adjustment_reason/{reason_id}"
    }
}