package com.example.weatec.features.my_account.domain.use_case

import com.example.weatec.features.my_account.domain.repository.MyAccountRepository


class UpdateUserDevicesCountUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(userId: Int, count: Int): Result<String> {
        return repository.updateUserDevicesCount(userId = userId, count = count)
    }
}