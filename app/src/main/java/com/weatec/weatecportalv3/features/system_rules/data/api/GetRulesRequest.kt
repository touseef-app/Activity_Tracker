package com.weatec.weatecportalv3.features.system_rules.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetRulesRequest(
    @SerializedName("adjust_type_cd")
    val adjustTypeCD: String? = null,
    @SerializedName("ref_rule_type_cd")
    val ruleType: String? = null,
    @SerializedName("group_id")
    val groupId: Int? = null,
    @SerializedName("final_yn")
    val finalYN: String? = null,
    @SerializedName("value_tx")
    val keywordURL: String? = null,
    @SerializedName("users,user_id")
    val userId: Int? = null,
    @SerializedName("device_id")
    val device: Int? = null,
    @SerializedName("points_adjust_nr")
    val points: String? = null,
    @SerializedName("starttime_dt")
    val startDate: String? = null,
    @SerializedName("endtime_dt")
    val endDate: String? = null,
    @SerializedName("expired_yn")
    val showExpiredTempRules: String? = null,
    @SerializedName("show_inactive")
    val showInactiveRules: String? = null,

    @SerializedName("activ_yn")
    val activeYN: String? = "Y",
    @SerializedName("order")
    val order: String? = "desc",
    @SerializedName("page")
    val page: Int? = null,
    @SerializedName("per_page")
    val perPage: Int? = AppConstants.PER_PAGE,
)