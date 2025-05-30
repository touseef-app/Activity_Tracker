package com.example.weatec.features.auth.domain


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

}