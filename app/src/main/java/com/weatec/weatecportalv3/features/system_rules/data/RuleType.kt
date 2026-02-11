package com.weatec.weatecportalv3.features.system_rules.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class RuleType(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("rule_type_cd")
    val ruleTypeCd: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
)