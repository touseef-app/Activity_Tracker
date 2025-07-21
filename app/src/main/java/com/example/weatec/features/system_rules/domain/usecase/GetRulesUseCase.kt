package com.example.weatec.features.system_rules.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.features.system_rules.data.api.GetRulesRequest
import com.example.weatec.features.system_rules.domain.repository.RulesRepository

class GetRulesUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(request: GetRulesRequest): Result<PaginationResponse<List<Rule>>> {
        return repository.getRules(request)
    }
}