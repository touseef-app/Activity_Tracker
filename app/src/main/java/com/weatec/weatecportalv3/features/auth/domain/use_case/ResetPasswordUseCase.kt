package com.weatec.weatecportalv3.features.auth.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.auth.domain.repository.AuthRepository

class ResetPasswordUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(token: String, password: String): Result<NoData> {
        return authRepository.resetPassword(token, password)
    }
}

