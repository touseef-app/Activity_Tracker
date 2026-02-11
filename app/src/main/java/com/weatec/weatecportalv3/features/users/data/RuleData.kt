package com.weatec.weatecportalv3.features.users.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 02/06/2025
 */
@Serializable
data class RuleData(
    @SerializedName("pointsrule_id")
    val id: Int? = null,
    @SerializedName("value_tx")
    val value: String? = null,
    @SerializedName("starttime_dt")
    val startTime: String? = null,
    @SerializedName("endtime_dt")
    val endTime: String? = null,
    //category
    // Todo -> Category key yet to be added
    @SerializedName("adjust_type_cd")
    val type: String? = null,
    @SerializedName("user_id")
    val userId: String? = null,
    @SerializedName("device_id")
    val deviceId: String? = null,
    @SerializedName("app_group_rule_id")
    val groupId: String? = null,
    @SerializedName("points_adjust_nr")
    val points: String? = null,
    @SerializedName("max_score_nr")
    val maxScore: String? = null,
    @SerializedName("final_yn")
    val finalYN: String? = null,

)