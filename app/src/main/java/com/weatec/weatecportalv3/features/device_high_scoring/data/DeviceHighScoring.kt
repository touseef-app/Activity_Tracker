package com.weatec.weatecportalv3.features.device_high_scoring.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceHighScoring(
    @SerializedName("devices_high_scoring_id") val devicesHighScoringId: Int?,
    @SerializedName("name_tx") val nameTx: String?,
    @SerializedName("device_tx") val deviceTx: String?,
    @SerializedName("user_name") val userName: String?,
    @SerializedName("group_name") val groupName: String?,
    @SerializedName("creat_dt") val creatDt: String?,
    @SerializedName("one_month_back_data") val oneMonthBackData: Int?,
    @SerializedName("two_month_back_data") val twoMonthBackData: Int?,
    @SerializedName("three_month_back_data") val threeMonthBackData: Int?,
    @SerializedName("total") val total: Int?
)