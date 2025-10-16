package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.users.data.RuleData
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class GetUserRulesUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int, page: Int, perPage: Int): Result<PaginationResponse<List<RuleData>>> {
        return usersRepository.getUserRules(userId = userId, page = page, perPage = perPage)
    }
}