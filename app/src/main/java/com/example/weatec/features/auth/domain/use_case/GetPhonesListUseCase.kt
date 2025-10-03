package com.example.weatec.features.auth.domain.use_case

import com.example.weatec.features.auth.data.api.PhoneDetail
import com.example.weatec.features.auth.domain.repository.AuthRepository

class GetPhonesListUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String): Result<List<PhoneDetail>> {
        return authRepository.getPhonesList(username)
    }
}

