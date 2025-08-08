package com.example.weatec.features.categories.data

import com.example.weatec.features.settings.data.RefCategoryLevel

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