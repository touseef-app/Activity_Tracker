package com.weatec.weatecportalv3.features.congregation_groups.data

import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.features.devices.data.Subscription
import com.weatec.weatecportalv3.features.roles.data.Role
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GroupUser(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("users_name_tx")
    val name: String? = null,
    @SerializedName("username_tx")
    val username: String? = null,
    @SerializedName("name_tx")
    val fullName: String? = null,
    @SerializedName("company_tx")
    val companyName: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("cell_tx")
    val cell: String? = null,
    @SerializedName("phone_tx")
    val phone: String? = null,
    @SerializedName("role")
    val role: Role? = null,

    @SerializedName("group_linking")
    val linkedGroups: List<GroupLink>? = null,
    @SerializedName("devices")
    val devices: List<DevicesInfo>? = null,
)

@Serializable
data class DevicesInfo(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("online_devices")
    val onlineDevices: Int? = null,
    @SerializedName("offline_devices")
    val offlineDevices: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("device_tx")
    val deviceTx: String? = null,
    @SerializedName("online_yn")
    val onlineYN: String? = null,
    @SerializedName("subscription")
    val subscription: Subscription? = null,
    @SerializedName("platform_tx")
    val platform: String? = null,
    @SerializedName("device_type")
    val deviceType: DeviceType? = null,
)