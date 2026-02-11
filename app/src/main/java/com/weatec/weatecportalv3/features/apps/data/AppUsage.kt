package com.weatec.weatecportalv3.features.apps.data

import com.weatec.weatecportalv3.features.devices.data.Device
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AppUsage(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("app_name_tx")
    val appNameTx: String? = null,
    @SerializedName("app_package_name")
    val appPackageName: String? = null,
    @SerializedName("time_spent_s")
    val timeSpent: Int? = null,
    @SerializedName("device")
    val device: Device? = null,
    @SerializedName("event_dt")
    val eventDate: String? = null,
)