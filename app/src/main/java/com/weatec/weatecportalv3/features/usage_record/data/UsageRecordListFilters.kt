package com.weatec.weatecportalv3.features.usage_record.data

import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.utils.getCurrentDate
import com.weatec.weatecportalv3.core.utils.getDateDaysAgo
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.core.data.DropdownItem

data class UsageRecordListFilters(
    val pageTitle: String? = null,
    val scoreFrom: String? = null,
    val scoreTo: String? = null,
    val appName: String? = null,
    val url: String? = null,
    val user: User? = null,
    val device: Device? = null,
    val source: DropdownItem? = null,
    val type: DropdownItem? = null,
    val startDate: String = getDateDaysAgo(14, DATE_FORMAT),
    val endDate: String = getCurrentDate(DATE_FORMAT),
) {
    fun appliedFiltersCount():Int  {
        val list = listOf(pageTitle,scoreFrom,scoreTo,appName,url,user,device,source,type,startDate,endDate)
        return list.filter { it != null }.size
    }

    companion object {
        const val DATE_FORMAT = "yyyy-MM-dd"
    }
}
