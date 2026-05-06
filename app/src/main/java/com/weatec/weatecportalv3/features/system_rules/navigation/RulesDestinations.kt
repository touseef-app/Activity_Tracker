package com.weatec.weatecportalv3.features.system_rules.navigation

import kotlinx.serialization.Serializable


@Serializable object RulesGraph

@Serializable object RulesList

@Serializable object RulesFilter

@Serializable object CheckRules

@Serializable
data class EditRuleDetails(val ruleId: Int?, val isAdding: Boolean = false)


