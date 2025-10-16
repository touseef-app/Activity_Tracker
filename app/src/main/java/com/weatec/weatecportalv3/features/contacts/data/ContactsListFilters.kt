package com.weatec.weatecportalv3.features.contacts.data

import com.weatec.weatecportalv3.core.data.StateData

data class ContactsListFilters(
    val userName: String? = null,
    val companyName: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val cell: String? = null,
    val address: String? = null,
    val city: String? = null,
    val state: StateData? = null,
    val zip: String? = null,
){
    fun appliedFiltersCount():Int  {
        val list = listOf(userName,companyName,email,phone,cell,address,city,state,zip)
        return list.filter { it != null }.size
    }
}