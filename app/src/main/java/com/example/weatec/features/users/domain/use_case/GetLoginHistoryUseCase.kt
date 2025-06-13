package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.api.LoginHistoryResponse
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetLoginHistoryUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(pagination: String, userId: String): Result<List<LoginHistoryResponse>> {
        return usersRepository.getLoginHistory(pagination = pagination, userId = userId)
    }
}