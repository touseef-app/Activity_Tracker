package com.weatec.weatecportalv3.features.apps.data

import com.weatec.weatecportalv3.core.data.DropdownItem

data class AppsListFilters(
    val appName: String? = null,
    val appID: String? = null,
    val packageName: String? = null,
    val userName: String? = null,
    val platform: DropdownItem? = null,
    val otherDeviceCategory: AppDeviceCategory = AppDeviceCategory(categoryId = 1),
//    val otherDeviceScoreLevel: String? = null,
    val phoneCategory: AppDeviceCategory = AppDeviceCategory(categoryId = 2),
//    val phoneScoreLevel: String? = null,

    ) {
    fun appliedFiltersCount(): Int {
        val list = listOf(
            appName,
            appID,
            packageName,
            platform,
            userName,
            otherDeviceCategory.categoryName,
            otherDeviceCategory.categoryLevel,
            phoneCategory.categoryName,
            phoneCategory.categoryLevel
        )
        return list.filter { it != null }.size
    }
}