package com.example.weatec.features.devices.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName


data class Device(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("online_yn")
    private val _status: String = "",
    @SerializedName("subscription_name_tx")
    val subscription: String? = null,
    @SerializedName("device_type_name_tx")
    val type: String? = null,
    @SerializedName("activ_yn")
    val activeState: String? = null,
    @SerializedName("type_tx")
    val source: String? = null,
    @SerializedName("platform_tx")
    val platform: String? = null,
    @SerializedName("ever_accountable_version_tx")
    val eaVersion: String? = null,
    @SerializedName("os_version_tx")
    val osVersion: String? = null,
    @SerializedName("device_tx")
    val deviceId: String? = null,
    @SerializedName("external_user_email")
    val email: String? = null,
    @SerializedName("note_tx")
    val notes: String? = null,
) {
    val status: String
        get() = if (_status == "Y") "Online" else "Offline"
}