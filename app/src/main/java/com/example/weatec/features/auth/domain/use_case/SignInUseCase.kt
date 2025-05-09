package com.example.weatec.features.auth.domain.use_case

import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class SignInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(signInInfo: SignInInfo): Flow<ApiResource<ApiResponse<SignInResponse>>> {
        return authRepository.signIn(signInInfo = signInInfo)
    }
}