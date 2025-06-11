package com.example.weatec.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AppInfo(
    @SerializedName("id")
    val id: Int? = 0,
    @SerializedName("app_title_tx")
    val appTitle: String? = null,
    @SerializedName("app_name_tx")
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