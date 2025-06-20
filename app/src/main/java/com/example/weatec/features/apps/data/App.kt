package com.example.weatec.features.apps.data

import com.google.gson.annotations.SerializedName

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
    @SerializedName("installer")
    val installerSourceName: String? = null,
    @SerializedName("app_platform_tx")
    val appPlatform: String? = null,
    @SerializedName("device_tx")
    val deviceTx: String? = null,
    @SerializedName("creat_dt")
    val firstSeenDate: String? = null,
    @SerializedName("mod_dt")
    val modifiedDate: String? = null,
    @SerializedName("categorization")
    val categorization: AppCategorization? = null,
)