package com.example.weatec.features.settings.data

import com.example.weatec.core.data.StateData
import com.example.weatec.features.devices.data.DropdownItem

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