package com.weatec.weatecportalv3.features.auth.domain.use_case

import com.weatec.weatecportalv3.features.auth.data.api.SignInResponse
import com.weatec.weatecportalv3.features.auth.domain.repository.AuthRepository

class GetCurrentUserUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): Result<SignInResponse> {
        return authRepository.getCurrentUser()
    }
}