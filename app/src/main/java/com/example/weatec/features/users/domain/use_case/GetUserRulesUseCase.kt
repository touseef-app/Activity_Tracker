package com.example.weatec.features.users.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.users.data.RuleData
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetUserRulesUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int, page: Int, perPage: Int): Result<PaginationResponse<List<RuleData>>> {
        return usersRepository.getUserRules(userId = userId, page = page, perPage = perPage)
    }
}