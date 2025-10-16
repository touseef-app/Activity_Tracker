package com.weatec.weatecportalv3.features.my_account.domain.use_case

import com.weatec.weatecportalv3.features.my_account.domain.repository.MyAccountRepository


class GetUserDevicesCountUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(userId: Int): Result<Int> {
        return repository.getUserDevicesCount(userId)
    }
}