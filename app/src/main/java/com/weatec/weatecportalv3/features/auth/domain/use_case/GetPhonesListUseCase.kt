package com.weatec.weatecportalv3.features.auth.domain.use_case

import com.weatec.weatecportalv3.features.auth.data.api.PhoneDetail
import com.weatec.weatecportalv3.features.auth.domain.repository.AuthRepository

class GetPhonesListUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String): Result<List<PhoneDetail>> {
        return authRepository.getPhonesList(username)
    }
}

