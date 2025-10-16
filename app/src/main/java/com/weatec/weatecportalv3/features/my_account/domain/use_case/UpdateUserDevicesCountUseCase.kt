package com.weatec.weatecportalv3.features.my_account.domain.use_case

import com.weatec.weatecportalv3.features.my_account.domain.repository.MyAccountRepository


class UpdateUserDevicesCountUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(userId: Int, count: Int): Result<String> {
        return repository.updateUserDevicesCount(userId = userId, count = count)
    }
}