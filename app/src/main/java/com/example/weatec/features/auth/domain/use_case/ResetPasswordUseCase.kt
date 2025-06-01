package com.example.weatec.features.auth.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.auth.domain.repository.AuthRepository

class ResetPasswordUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(token: String, password: String): Result<NoData> {
        return authRepository.resetPassword(token, password)
    }
}

