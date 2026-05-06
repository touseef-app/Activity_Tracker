package com.weatec.weatecportalv3.features.incidents.data

import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.core.data.DropdownItem

data class IncidentListFilters(
    val incidentId: String? = null,
    val incidentName: String? = null,
    val user: User? = null,
    val status: IncidentStatus? = null,
    val description: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val scoreFrom: String? = null,
    val scoreTo: String? = null,
    val appName: String? = null,
    val congregation: CongregationGroup? = null,
    val device: Device? = null,
    val usageType: DropdownItem? = null,
    val deviceType: DeviceType? = null,
    val source: String? = null,
) {
    fun appliedFiltersCount():Int  {
        val list = listOf(incidentId,incidentName,user,status,description,startDate,endDate, scoreFrom, scoreTo, appName, congregation, device, usageType, deviceType, source)
        return list.filter { it != null }.size
    }

    companion object {
        const val DATE_FORMAT = "yyyy-MM-dd"
    }
}