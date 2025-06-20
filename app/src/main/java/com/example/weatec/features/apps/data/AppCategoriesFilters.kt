package com.example.weatec.features.apps.data


data class AppCategoriesFilters(
    val categoryName: String? = null,
    val categoryID: String? = null,
    val categoryType: String? = null,
    val categoryLevel: AppCategoryLevel? = null,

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