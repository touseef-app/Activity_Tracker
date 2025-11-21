package com.weatec.weatecportalv3.features.reports.data

import com.google.gson.annotations.SerializedName

data class SpecificAppUserReportData(
    @SerializedName("count")
    val count: SpecificAppUserCount = SpecificAppUserCount(),
    @SerializedName("users")
    val users: List<SpecificAppUser> = emptyList(),
    @SerializedName("unassigned-devices")
    val unassignedDevices: List<Any> = emptyList(),
)

data class SpecificAppUserCount(
    @SerializedName("records")
    val records: Int = 0,
    @SerializedName("phone_devices")
    val phoneDevices: Int = 0,
    @SerializedName("other_devices")
    val otherDevices: Int = 0,
    @SerializedName("users")
    val users: Int = 0,
)
data class SpecificAppUser(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("devices")
    val devices: Int? = null,
)