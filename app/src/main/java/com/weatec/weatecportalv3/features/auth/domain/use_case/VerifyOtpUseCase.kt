package com.weatec.weatecportalv3.features.auth.domain.use_case

import com.weatec.weatecportalv3.features.auth.domain.repository.AuthRepository

class VerifyOtpUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, otp: String): Result<String> {
        return authRepository.verifyOtp(username = username, otp)
    }
}

