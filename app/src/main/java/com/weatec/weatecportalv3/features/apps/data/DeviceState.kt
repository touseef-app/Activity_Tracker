package com.weatec.weatecportalv3.features.apps.data

import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import kotlinx.serialization.Serializable

@Serializable
data class DeviceState(
    val selectedGuideline: AppGuidelineCategory? = null,
    val selectedAppType: AppType? = null,
    val selectedCategoryLevel: RefCategoryLevel? = null,
    val manualScore: String? = null
)