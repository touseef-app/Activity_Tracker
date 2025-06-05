package com.example.weatec.features.usage_record.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


@Serializable
data class Event(
    @SerializedName("event_id")
    val eventId: Int? = null,
    @SerializedName("title_tx")
    private val _title: String? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("score_nr")
    val score: String? = null,
    @SerializedName("type_cd")
    val type: String? = null,
    val unScoreAble: String? = null,
    @SerializedName("url_tx")
    val url: String? = null,
    @SerializedName("user_name_tx")
    val userName: String? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
    @SerializedName("event_dt")
    val eventDate: String? = null,
    @SerializedName("device_name_tx")
    val device: String? = null,
    @SerializedName("device_id")
    val deviceId: String? = null,
    @SerializedName("device_internal_id")
    val deviceIdInternal: Int? = null,
    @SerializedName("source_cd")
    val source: String? = null,
    @SerializedName("extra")
    val extra: AppInfo? = null,
) {
    val title: String?
        get() = _title?.replace("\n", " ")
}

@Serializable
data class AppInfo(
    @SerializedName("app_title_tx")
    val appName: String? = null,
    @SerializedName("app_package_name")
    val appPackageName: String? = null,
    @SerializedName("installer")
    val installerSourceName: String? = null,
    @SerializedName("app_platform_tx")
    val appPlatform: String? = null,
    @SerializedName("device_tx")
    val deviceTx: String? = null,
)

