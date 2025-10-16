package com.weatec.weatecportalv3.features.apps.data

import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel


data class AppCategoriesFilters(
    val categoryName: String? = null,
    val categoryID: String? = null,
    val categoryType: String? = null,
    val categoryLevel: RefCategoryLevel? = null,

    ) {
    fun appliedFiltersCount(): Int {
        val list = listOf(
            categoryName,
            categoryID,
            categoryType,
            categoryLevel
        )
        return list.filter { it != null }.size
    }
}