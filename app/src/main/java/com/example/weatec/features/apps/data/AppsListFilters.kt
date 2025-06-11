package com.example.weatec.features.apps.data

data class AppsListFilters(
    val appName: String? = null,
    val appID: String? = null,
    val packageName: String? = null,
    val platform: AppPlatform? = null,
    val otherDeviceCategoryName: String? = null,
    val otherDeviceScoreLevel: String? = null,
    val phoneCategoryName: String? = null,
    val phoneScoreLevel: String? = null,

    ) {
    fun appliedFiltersCount(): Int {
        val list = listOf(
            appName,
            appID,
            packageName,
            platform,
            otherDeviceCategoryName,
            otherDeviceScoreLevel,
            phoneCategoryName,
            phoneScoreLevel
        )
        return list.filter { it != null }.size
    }
}