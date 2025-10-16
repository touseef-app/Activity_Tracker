package com.weatec.weatecportalv3.features.system_rules.data

import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup

data class RulesListFilters(
    val ruleType: RuleType? = null,
    val pointsType: String? = null,
    val group: CongregationGroup? = null,
    val finalYN: String? = null,
    val keywordURL: String? = null,
    val user: RuleUser? = null,
    val device: RuleDevice? = null,
    val pointsFrom: String? = null,
    val pointsTo: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val showExpiredTempRules: Boolean? = null,
    val showInactiveRules: Boolean? = null,
) {
    fun appliedFiltersCount(): Int {
        val list = listOf(
            ruleType,
            pointsType,
            group,
            finalYN,
            keywordURL,
            user,
            device,
            pointsFrom,
            pointsTo,
            startDate,
            endDate,
            showExpiredTempRules,
            showInactiveRules
        )
        return list.filter { it != null }.size
    }
}