package com.weatec.weatecportalv3.features.sms_history.data

data class SmsHistoryFilters(
    val message: String? = null,
    val recipient: String? = null,
    val status: String? = null,
    val date: String? = null,
) {
    fun appliedFiltersCount(): Int {
        val list = listOf( message, recipient, status, date )
        return list.filter { it != null }.size
    }
}