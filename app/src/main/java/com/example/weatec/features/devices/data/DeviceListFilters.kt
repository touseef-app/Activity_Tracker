package com.example.weatec.features.devices.data

import com.example.weatec.core.data.DropdownItem

data class DeviceListFilters(
    var deviceName: String? = null,
    var deviceSource: DropdownItem? = null,
    var devicePlatform: DropdownItem? = null,
    var deviceAssignment: DropdownItem? = null,
    var deviceStatus: String? = null,
) {
    fun appliedFiltersCount():Int  {
        val list = listOf(deviceName,deviceSource,devicePlatform,deviceAssignment)
        return list.filter { it != null }.size
    }
}