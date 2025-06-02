package com.example.weatec.features.auth.domain.use_case

import com.example.weatec.features.auth.domain.repository.AuthRepository

class ForgotPasswordUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, phone: String, email: String?, resendToken: Boolean?): Result<String> {
        return authRepository.forgotPassword(username = username, phone = phone, email = email, resendToken = resendToken)
    }
}

