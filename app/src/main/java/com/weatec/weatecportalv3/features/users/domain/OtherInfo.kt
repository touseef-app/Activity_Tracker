package com.weatec.weatecportalv3.features.users.domain

import android.content.Context
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.Division
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData

data class OtherInfo(
    val congregationGroup: CongregationGroup? = null,
    val divisionAccess: List<Division> = emptyList(),
    val tempDivisionAccess: List<Division> = emptyList(),
    val wmrcGroup: WmrcGroupData? = null,
    val billableDevice: String = "",
    val autoDeviceBilling: Boolean = false,
    val note: String = "",
){
    /*fun validateMe(): OtherInfo?{

        if ( congregationGroup?.name.isNullOrEmpty() || wmrcGroup?.type.isNullOrEmpty() ){
            return null
        }
        return this
    }*/
    fun validateAndFindInvalidField(context: Context): ValidationResult<OtherInfo>{
        return when {
            congregationGroup?.name.isNullOrEmpty() -> ValidationResult(null,context.getString(R.string.congregation))
            wmrcGroup?.type.isNullOrEmpty() -> ValidationResult(null,context.getString(R.string.wmrc_group))
            else -> ValidationResult(this, null)
        }
    }

}