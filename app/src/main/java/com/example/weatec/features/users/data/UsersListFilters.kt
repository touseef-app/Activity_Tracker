package com.example.weatec.features.users.data

import com.example.weatec.features.roles.data.Role

data class UsersListFilters(
    val userName: String? = null,
    val companyName: String? = null ,
    val selectedUserType: Role? = null
){
    fun appliedFiltersCount():Int  {
        val list = listOf(userName,companyName,selectedUserType?.name)
        return list.filter { it != null }.size
    }
}