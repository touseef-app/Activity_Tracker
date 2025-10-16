package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.data.api.LoginHistoryResponse
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class GetLoginHistoryUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(pagination: String, userId: String): Result<List<LoginHistoryResponse>> {
        return usersRepository.getLoginHistory(pagination = pagination, userId = userId)
    }
}