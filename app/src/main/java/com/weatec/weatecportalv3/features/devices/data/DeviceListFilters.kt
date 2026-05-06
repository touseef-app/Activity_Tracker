package com.weatec.weatecportalv3.features.devices.data

import com.weatec.weatecportalv3.core.data.DropdownItem

data class DeviceListFilters(
    var deviceName: String? = null,
    var deviceSource: DropdownItem? = null,
    var devicePlatform: DropdownItem? = null,
    var deviceAssignment: DropdownItem? = null,
    var deviceType: DeviceType? = null,
    var deviceId: String? = null,
    var subscriptionName: String? = null,
    var subscriptionEmail: String? = null,
    var deviceStatus: String? = null,
    var globalSearch: String? = null,
) {
    fun appliedFiltersCount():Int  {
        val list = listOf(deviceName,deviceSource,devicePlatform,deviceAssignment,deviceType,globalSearch, deviceId, subscriptionName, subscriptionEmail )
        return list.filter { it != null }.size
    }
}