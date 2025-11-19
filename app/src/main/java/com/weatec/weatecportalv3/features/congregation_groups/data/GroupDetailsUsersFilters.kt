package com.weatec.weatecportalv3.features.congregation_groups.data

data class GroupDetailsUsersFilters(
    val userId: String? = null,
    val name: String? = null,
    val email: String? = null,
    val company: String? = null,
    val phone: String? = null,
    val wmrcGroup: String? = null,
) {
    fun appliedFiltersCount():Int  {
        val list = listOf(name,userId,email,company,phone,wmrcGroup)
        return list.filter { it != null }.size
    }
}