package com.example.weatec.features.congregation_groups.data

import com.google.gson.annotations.SerializedName

data class GroupUser(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("users_name_tx")
    val name: String? = null,
    @SerializedName("company_tx")
    val companyName: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("cell_tx")
    val cell: String? = null,
    @SerializedName("phone_tx")
    val phone: String? = null,

    @SerializedName("group_linking")
    val linkedGroups: List<GroupLink>? = null,
    @SerializedName("devices")
    val devices: List<DevicesInfo>? = null,
)

data class DevicesInfo(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("online_devices")
    val onlineDevices: Int? = null,
    @SerializedName("offline_devices")
    val offlineDevices: Int? = null,
)