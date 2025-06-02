package com.example.weatec.features.auth.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.auth.domain.repository.AuthRepository

class VerifyOtpUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, otp: String): Result<String> {
        return authRepository.verifyOtp(username = username, otp)
    }
}

