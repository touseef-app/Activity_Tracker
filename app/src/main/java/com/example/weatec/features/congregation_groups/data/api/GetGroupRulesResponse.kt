package com.example.weatec.features.congregation_groups.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.example.weatec.features.system_rules.data.Rule
import com.google.gson.annotations.SerializedName

data class GetGroupRulesResponse(
    @SerializedName("rules")
    val rules: List<Rule>?,
)