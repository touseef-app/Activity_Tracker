package com.example.weatec.features.apps.data

import com.example.weatec.features.settings.data.RefCategoryLevel

data class DeviceState(
    val selectedGuideline: AppGuidelineCategory? = null,
    val selectedAppType: AppType? = null,
    val selectedCategoryLevel: RefCategoryLevel? = null,
    val manualScore: String? = null
)