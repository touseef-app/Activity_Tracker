package com.weatec.weatecportalv3.features.system_rules.data

import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
data class Rule(
    @SerializedName("pointsrule_id") val pointsRuleId: Int? = null,

    @SerializedName("points_adjust_nr") val pointsAdjustNr: String? = null,

    @SerializedName("max_score_nr") val maxScoreNr: String? = null,

    @SerializedName("final_yn") val finalYn: String? = null,

    @SerializedName("starttime_dt") val startTimeDt: String? = null,

    @SerializedName("endtime_dt") val endTimeDt: String? = null,

    @SerializedName("day_of_week") val dayOfWeek: String? = null,

    @SerializedName("ref_rule_type_cd") val refRuleTypeCd: String? = null,

    @SerializedName("value_tx") val valueTx: String? = null,

    @SerializedName("creat_dt") val creatDt: String? = null,

    @SerializedName("creat_by") val creatBy: Int? = null,

    @SerializedName("mod_dt") val modDt: String? = null,

    @SerializedName("mod_by") val modBy: Int? = null,

    @SerializedName("activ_yn") val activYn: String? = null,

    @SerializedName("device_id") val deviceId: Int? = null,

    @SerializedName("app_points_adjust_nr") val appPointsAdjustNr: String? = null,

    @SerializedName("app_max_score_nr") val appMaxScoreNr: String? = null,

    @SerializedName("phone_points_adjust_nr") val phonePointsAdjustNr: String? = null,

    @SerializedName("phone_max_score_nr") val phoneMaxScoreNr: String? = null,

    @SerializedName("phone_app_points_adjust_nr") val phoneAppPointsAdjustNr: String? = null,

    @SerializedName("phone_app_max_score_nr") val phoneAppMaxScoreNr: String? = null,

    @SerializedName("user_id") val userId: String? = null,

    @SerializedName("adjust_type_cd") val adjustTypeCd: String? = null,

    @SerializedName("ref_category_id") val refCategoryId: Int? = null,

    @SerializedName("expired_at_dt") val expiredAtDt: String? = null,

    @SerializedName("device_type_tx") val deviceTypeTx: String? = null,

    @SerializedName("usage_type_tx") val usageTypeTx: String? = null,

    @SerializedName("apps_tx") val appsTx: String? = null,

    @SerializedName("app_platform_tx") val appPlatformTx: String? = null,

    @SerializedName("app_group_rule_id") val appGroupRuleId: Int? = null,

    @SerializedName("email_tx") val emailTx: String? = null,

    @SerializedName("device_source_cd") val deviceSourceCd: String? = null,

    @SerializedName("skip_initial_review") val skipInitialReview: String? = null,

    @SerializedName("mdm_other_points_adjust_nr") val mdmOtherPointsAdjustNr: String? = null,

    @SerializedName("mdm_other_max_score_nr") val mdmOtherMaxScoreNr: String? = null,

    @SerializedName("mdm_other_app_points_adjust_nr") val mdmOtherAppPointsAdjustNr: String? = null,

    @SerializedName("mdm_other_app_max_score_nr") val mdmOtherAppMaxScoreNr: String? = null,

    @SerializedName("mdm_points_adjust_nr") val mdmPointsAdjustNr: String? = null,

    @SerializedName("mdm_max_score_nr") val mdmMaxScoreNr: String? = null,

    @SerializedName("mdm_app_points_adjust_nr") val mdmAppPointsAdjustNr: String? = null,

    @SerializedName("mdm_app_max_score_nr") val mdmAppMaxScoreNr: String? = null,

    @SerializedName("device") val device: RuleDevice? = null,

    @SerializedName("user") val user: RuleUser? = null,

    @SerializedName("category") val category:  @Contextual Any? = null,

    @SerializedName("groups") val groups: List<CongregationGroup>? = null,

    @SerializedName("event_id") val eventId: Int? = null,

    @SerializedName("total_points_nr") val totalPoints: String? = null,

    @SerializedName("hit_count_nr") val timesSeen: String? = null,

    )

@Serializable
data class RuleUser(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("user_name_tx")
    val name: String? = null
)

@Serializable
data class RuleDevice(
    @SerializedName("device_id")
    val deviceId: Int? = null,
    @SerializedName("device_name_tx")
    val name: String? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
)

fun Rule.toUpdateRequest(): RuleUpdateRequest {
    return RuleUpdateRequest(
        pointsRuleId = pointsRuleId,
        pointsAdjustNr = pointsAdjustNr,
        maxScoreNr = maxScoreNr,
        finalYn = finalYn,
        startTimeDt = startTimeDt,
        endTimeDt = endTimeDt,
        dayOfWeek = dayOfWeek,
        refRuleTypeCd = refRuleTypeCd,
        valueTx = valueTx,
        creatDt = creatDt,
        creatBy = creatBy,
        modDt = modDt,
        modBy = modBy,
        activYn = activYn,
        deviceId = deviceId,
        appPointsAdjustNr = appPointsAdjustNr,
        appMaxScoreNr = appMaxScoreNr,
        phonePointsAdjustNr = phonePointsAdjustNr,
        phoneMaxScoreNr = phoneMaxScoreNr,
        phoneAppPointsAdjustNr = phoneAppPointsAdjustNr,
        phoneAppMaxScoreNr = phoneAppMaxScoreNr,
        userId = userId,
        adjustTypeCd = adjustTypeCd,
        refCategoryId = refCategoryId,
        expiredAtDt = expiredAtDt,
        deviceTypeTx = deviceTypeTx,
        usageTypeTx = usageTypeTx,
        appsTx = appsTx,
        appPlatformTx = appPlatformTx,
        appGroupRuleId = appGroupRuleId,
        emailTx = emailTx,
        deviceSourceCd = deviceSourceCd,
        skipInitialReview = skipInitialReview,
        mdmOtherPointsAdjustNr = mdmOtherPointsAdjustNr,
        mdmOtherMaxScoreNr = mdmOtherMaxScoreNr,
        mdmOtherAppPointsAdjustNr = mdmOtherAppPointsAdjustNr,
        mdmOtherAppMaxScoreNr = mdmOtherAppMaxScoreNr,
        mdmPointsAdjustNr = mdmPointsAdjustNr,
        mdmMaxScoreNr = mdmMaxScoreNr,
        mdmAppPointsAdjustNr = mdmAppPointsAdjustNr,
        mdmAppMaxScoreNr = mdmAppMaxScoreNr,
        eventId = eventId,
        totalPoints = totalPoints,
        timesSeen = timesSeen,
    )
}