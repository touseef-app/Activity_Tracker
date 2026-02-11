package com.weatec.weatecportalv3.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class App(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("app_group_id")
    val appGroupId: Int? = null,
    @SerializedName("app_title_tx")
    val appTitle: String? = null,
    @SerializedName("app_name_tx")
    val appName: String? = null,
    @SerializedName("app_package_name")
    val appPackageName: String? = null,
    @SerializedName("app_description_tx")
    val appDescription: String? = null,
    @SerializedName("app_type_nr")
    val appTypeNr: Int? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
    @SerializedName("app_private_confirmed")
    val appPrivateConfirmed: Int? = null,
    @SerializedName("app_hash")
    val appHash: String? = null,
    @SerializedName("installer")
    val installerSourceName: String? = null,
    @SerializedName("app_platform_tx")
    val appPlatform: String? = null,
    @SerializedName("device_tx")
    val deviceTx: String? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
    @SerializedName("app_first_seen")
    val firstSeenDate: String? = null,
    @SerializedName("mod_dt")
    val modifiedDate: String? = null,
    @SerializedName("categorization")
    val categorization: AppCategorization? = null,
    @SerializedName("category_id")
    val categoryId: Int? = null,
    @SerializedName("category_original_score_nr")
    val categoryOriginalScoreNr: Int? = null,
    @SerializedName("category_points_nr")
    val categoryPointsNr: Int? = null,
    @SerializedName("status_nr")
    val statusNr: Int? = null,
    @SerializedName("creat_by")
    val createdBy: Int? = null,
    @SerializedName("mod_by")
    val modifiedBy: Int? = null,
    @SerializedName("track_view_url")
    val trackViewUrl: String? = null,
    //TODO: this is needed enable when server is fixed. currently server sends empty array or object
//    @SerializedName("modified_summary")
//    val modifiedSummary: ModifiedSummary? = null,
    @SerializedName("device_internal_id")
    val deviceInternalId: Int? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name_tx")
    val userName: String? = null,
    @SerializedName("app_image_url")
    val appImage: String? = null,
    @SerializedName("sources")
    val sources: List<Int?>? = null,

    @SerializedName("app_id")
    val appId: Int? = null,
    @SerializedName("_method")
    private val _method: String? = "PUT",
)

@Serializable
data class ModifiedSummary(
    @SerializedName("device_internal_id")
    val deviceInternalId: Int? = null,

    @SerializedName("device_platform_tx")
    val devicePlatformTx: String? = null,

    @SerializedName("device_tx")
    val deviceTx: String? = null,

    @SerializedName("app_source")
    val appSource: String? = null,

    @SerializedName("type_cd")
    val typeCd: String? = null
)