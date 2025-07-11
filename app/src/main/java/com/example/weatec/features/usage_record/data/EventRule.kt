package com.example.weatec.features.usage_record.data

import com.google.gson.annotations.SerializedName

data class EventRule(
    @SerializedName("event_id")
    val eventId: Int? = null,
    @SerializedName("ref_rule_type_cd")
    val ruleType: String? = null,
    @SerializedName("points_adjust_nr")
    val eachRulePoints: String? = null,
    @SerializedName("max_score_nr")
    val maxPoints: String? = null,
    @SerializedName("total_points_nr")
    val totalPoints: String? = null,
    @SerializedName("hit_count_nr")
    val timesSeen: String? = null,
    @SerializedName("adjust_type_cd")
    val pointsType: String? = null,
    @SerializedName("value_tx")
    val url: String? = null,
    @SerializedName("starttime_dt")
    val startTime: String? = null,
    @SerializedName("endtime_dt")
    val endTime: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
)