package com.weatec.weatecportalv3.features.system_rules.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class SiteRulesData(
    @SerializedName("v_point_total")
    val vPointTotal: Int? = null,

    @SerializedName("v_percent_total")
    val vPercentTotal: Int? = null,

    @SerializedName("skip_initial_review")
    val skipInitialReview: Int? = null,

    @SerializedName("event_rules")
    val eventRules: List<EventRule>? = null,

    @SerializedName("v_final_total")
    val vFinalTotal: Double? = null
)

@Serializable
data class EventRule(
    @SerializedName("event_id")
    val eventId: String? = null,

    @SerializedName("rule_id")
    val ruleId: Int? = null,

    @SerializedName("points_adjust_nr")
    val pointsAdjustNr: String? = null,

    @SerializedName("final_yn")
    val finalYn: String? = null,

    @SerializedName("value_tx")
    val valueTx: String? = null,

    @SerializedName("starttime_dt")
    val startTimeDt: String? = null,

    @SerializedName("endtime_dt")
    val endTimeDt: String? = null,

    @SerializedName("rule_creat_dt")
    val ruleCreateDt: String? = null,

    @SerializedName("ref_rule_type_cd")
    val refRuleTypeCd: String? = null,

    @SerializedName("adjust_type_cd")
    val adjustTypeCd: String? = null,

    @SerializedName("max_score_nr")
    val maxScoreNr: String? = null,

    @SerializedName("total_points_nr")
    val totalPointsNr: String? = null,

    @SerializedName("hit_count_nr")
    val hitCountNr: Int? = null
)

