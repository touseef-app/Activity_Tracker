package com.example.weatec.features.my_account.domain.use_case

import com.example.weatec.core.data.api.User
import com.example.weatec.features.my_account.domain.repository.MyAccountRepository


class GetUserDetailsUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(userId: Int): Result<User> {
        return repository.getUserDetails(userId)
    }
}