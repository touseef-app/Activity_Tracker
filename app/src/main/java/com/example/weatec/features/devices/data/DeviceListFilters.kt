package com.example.weatec.features.devices.data

data class DeviceListFilters(
    val deviceName: String = "",
    val deviceSource: String = "",
    val devicePlatform: String = "",
    val deviceAssignment: String = ""
) {
    fun appliedFiltersCount():Int  {
        val list = listOf(deviceName,deviceSource,devicePlatform,deviceAssignment)
        return list.filter { !it.isEmpty() }.size
    }
}