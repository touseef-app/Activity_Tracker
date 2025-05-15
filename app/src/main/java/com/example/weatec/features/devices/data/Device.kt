package com.example.weatec.features.devices.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName


data class Device(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("online_yn")
    private val _status: String = "",
    @SerializedName("subscription_name_tx")
    val subscription: String? = "",
    @SerializedName("device_type_name_tx")
    val type: String = "",
    @SerializedName("activ_yn")
    val activeState: String = "",
    @SerializedName("type_tx")
    val source: String = "",
    @SerializedName("platform_tx")
    val platform: String = "Windows",
    @SerializedName("ever_accountable_version_tx")
    val eaVersion: String = "22-39-525-Jan-2025",
    @SerializedName("os_version_tx")
    val osVersion: String = "Microsoft Windows 11",
    @SerializedName("device_tx")
    val deviceId: String = "z56edwqmtyzhrc2j3msh9xkxb8xwhy",
    @SerializedName("external_user_email")
    val email: String = "martincenter@emypeople.net",
    @SerializedName("note_tx")
    val notes: String = "this is note",
) {
    val status: String
        get() = if (_status == "Y") "Online" else "Offline"
}