package com.weatec.weatecportalv3.features.email_templates.data


data class EmailHistoryFilters(
    val batch: String? = null,
    val subject: String? = null ,
    val recipient: String? = null,
    val status: String? = null,
    val startDate: String? = null,
){
    fun appliedFiltersCount():Int  {
        val list = listOf( batch, subject, recipient, status, startDate)
        return list.filter { it != null }.size
    }

    companion object {
        const val DATE_FORMAT = "yyyy-MM-dd"
    }
}