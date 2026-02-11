package com.weatec.weatecportalv3.features.system_rules.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetRuleCommentsRequest(
    @SerializedName("rule_id")
    val ruleId: Int? = null,
    @SerializedName("comment_tx")
    val newComment: String? = null,
)