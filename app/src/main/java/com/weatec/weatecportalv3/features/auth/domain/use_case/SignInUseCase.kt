package com.weatec.weatecportalv3.features.auth.domain.use_case

import com.weatec.weatecportalv3.features.auth.data.api.SignInInfo
import com.weatec.weatecportalv3.features.auth.data.api.SignInResponse
import com.weatec.weatecportalv3.features.auth.domain.repository.AuthRepository

class SignInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(signInInfo: SignInInfo): Result<SignInResponse> {
        return authRepository.signIn(signInInfo = signInInfo)
    }
}

