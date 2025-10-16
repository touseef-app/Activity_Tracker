package com.weatec.weatecportalv3.features.system_rules.navigation

import kotlinx.serialization.Serializable


@Serializable object RulesGraph

@Serializable object RulesList

@Serializable object RulesFilter

@Serializable
data class EditRuleDetails(val ruleId: Int?)


