package com.example.weatec.features.auth.domain.use_case

import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.domain.repository.AuthRepository

class SignInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(signInInfo: SignInInfo): Result<SignInResponse> {
        return authRepository.signIn(signInInfo = signInInfo)
    }
}

