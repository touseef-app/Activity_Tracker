package com.weatec.weatecportalv3.features.auth.domain

import com.weatec.weatecportalv3.features.auth.data.api.PhoneDetail
import kotlinx.serialization.Serializable

@Serializable
data class ForgotPasswordInfo(
    val recoveryOption: String? = null,
    val email: String? = null,
    val userName: String? = null,
    val phone: PhoneDetail? = null,
){
    fun validateMe(): ForgotPasswordInfo?{
        if ( recoveryOption == null || userName.isNullOrEmpty() || phone == null ){
            return null
        }
        return this
    }

    fun validateWithEmail(): ForgotPasswordInfo?{
        if ( recoveryOption == null || email.isNullOrEmpty() || userName.isNullOrEmpty() || phone == null ){
            return null
        }
        return this
    }

}