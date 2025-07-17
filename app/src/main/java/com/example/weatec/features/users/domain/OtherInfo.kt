package com.example.weatec.features.users.domain

import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.WmrcGroupData

data class OtherInfo(
    val congregationGroup: CongregationGroup? = null,
    val temporaryDivisionAccess: List<CongregationGroup> = emptyList(),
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