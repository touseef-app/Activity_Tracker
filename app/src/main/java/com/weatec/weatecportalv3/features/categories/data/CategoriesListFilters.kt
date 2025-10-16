package com.weatec.weatecportalv3.features.categories.data

import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel

data class CategoriesListFilters(
    val sourceId: String? = null,
    val name: String? = null,
    val type: CategoryType? = null,
    val level: RefCategoryLevel? = null,
    val topLevelName: String? = null,
) {
    fun appliedFiltersCount():Int  {
        val list = listOf(sourceId, name, type, level, topLevelName)
        return list.filter { it != null }.size
    }
}