package com.example.weatec.features.auth.domain.use_case

import com.example.weatec.features.auth.data.api.Username
import com.example.weatec.features.auth.domain.repository.AuthRepository

class GetUsernamesUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String): Result<List<Username>> {
        return authRepository.getUsernames(email)
    }
}

