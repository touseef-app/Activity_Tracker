package com.example.weatec.features.auth.navigation

import com.example.weatec.features.auth.domain.ForgotPasswordInfo
import kotlinx.serialization.Serializable


@Serializable
object LoginScreen

@Serializable
object ForgotPassword

@Serializable
data class OtpVerification(val request: ForgotPasswordInfo)

@Serializable
data class ResetPassword(val token: String)