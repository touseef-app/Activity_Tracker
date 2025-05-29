package com.example.weatec.features.users.domain

import com.example.weatec.features.users.data.api.GroupFilterData
import com.example.weatec.features.users.data.api.WmrcGroupData

data class OtherInfo(
    val congregationGroup: GroupFilterData? = null,
    val temporaryDivisionAccess: List<GroupFilterData> = emptyList(),
    val wmrcGroup: WmrcGroupData? = null,
    val billableDevice: String = "",
    val autoDeviceBilling: Boolean = false,
    val note: String = "",
){
    fun validateMe(): OtherInfo?{

        if ( congregationGroup?.name.isNullOrEmpty() || wmrcGroup?.type.isNullOrEmpty() ){
            return null
        }
        return this
    }

}