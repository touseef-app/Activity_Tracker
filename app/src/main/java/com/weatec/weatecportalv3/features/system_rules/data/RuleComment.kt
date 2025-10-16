package com.weatec.weatecportalv3.features.system_rules.data

import com.google.gson.annotations.SerializedName

class RuleComment(
    @SerializedName("id")
    val commentId: Int? = null,
    @SerializedName("rule_id")
    val ruleId: Int? = null,
    @SerializedName("comment_tx")
    val comment: String? = null,
)