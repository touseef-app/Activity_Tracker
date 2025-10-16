package com.weatec.weatecportalv3.features.auth.navigation

import kotlinx.serialization.Serializable


@Serializable
object LoginScreen

@Serializable
object ForgotPassword

@Serializable
data class OtpVerification(val requestJson: String)

@Serializable
data class ResetPassword(val token: String)