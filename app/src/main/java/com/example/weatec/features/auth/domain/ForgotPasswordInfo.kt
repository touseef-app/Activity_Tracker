package com.example.weatec.features.auth.domain

import kotlinx.serialization.Serializable

@Serializable
data class ForgotPasswordInfo(
    val recoveryOption: String? = null,
    val email: String? = null,
    val userName: String? = null,
    val phone: String? = null,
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