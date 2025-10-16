package com.weatec.weatecportalv3.features.settings.navigation

import kotlinx.serialization.Serializable


@Serializable
object SettingsGraph

@Serializable
object SettingsList

@Serializable
object SettingsFilter

@Serializable
data class EditSettingDetails(val settingId: Int, val settingTitle: Int)

@Serializable
object RefLevelsList

@Serializable
data class EditRefLevelDetails(val refLevelCd: String)

@Serializable
object RefCategoryLevelsList

@Serializable
data class EditRefCategoryLevelDetails(val refCategoryLevelCd: String)

@Serializable
object ScoreAdjustmentReasonsList

@Serializable
data class EditScoreAdjustmentReason(val reasonId: Int)

@Serializable
object ContactTypesList

@Serializable
data class EditContactTypeDetails(val type: String)

@Serializable
object HeaderLinksList

@Serializable
data class EditHeaderLinkDetails(val id: Int?)

@Serializable
object QuickScoreAdjustmentFlagsList

@Serializable
data class EditScoreAdjustmentFlag(val id: Int?)