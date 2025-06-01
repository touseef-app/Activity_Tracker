package com.example.weatec.features.auth.domain

import kotlinx.serialization.Serializable

@Serializable
data class ForgotPasswordInfo(
    val recoveryOption: String? = null,
    val email: String = "",
    val userName: String = "",
    val phone: String? = null,
){
    fun validateMe(): ForgotPasswordInfo?{
        if ( recoveryOption == null || userName.isEmpty() || phone == null ){
            return null
        }
        return this
    }

    fun validateWithEmail(): ForgotPasswordInfo?{
        if ( recoveryOption == null || email.isEmpty() || userName.isEmpty() || phone == null ){
            return null
        }
        return this
    }

}