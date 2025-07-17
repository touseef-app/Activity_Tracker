package com.example.weatec.features.settings.navigation

import kotlinx.serialization.Serializable


@Serializable
object SettingsGraph

@Serializable
object SettingsList

@Serializable
object SettingsFilter

@Serializable
data class SettingDetails(val settingId: Int, val settingTitle: Int)