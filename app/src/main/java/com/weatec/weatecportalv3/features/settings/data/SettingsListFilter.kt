package com.weatec.weatecportalv3.features.settings.data

data class SettingsListFilter(
    val module: String? = null,
    val type: String? = null,
    val description: String? = null,
){
    fun appliedFiltersCount():Int  {
        val list = listOf(module,type,description)
        return list.filter { it != null }.size
    }
}