package com.example.weatec.features.apps.data

data class DeviceState(
    val selectedGuideline: AppGuidelineCategory? = null,
    val selectedAppType: AppType? = null,
    val selectedCategoryLevel: AppCategoryLevel? = null,
    val manualScore: String? = null
)