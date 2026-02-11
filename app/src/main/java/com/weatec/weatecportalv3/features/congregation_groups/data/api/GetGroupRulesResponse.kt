package com.weatec.weatecportalv3.features.congregation_groups.data.api

import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetGroupRulesResponse(
    @SerializedName("rules")
    val rules: List<Rule>?,
)