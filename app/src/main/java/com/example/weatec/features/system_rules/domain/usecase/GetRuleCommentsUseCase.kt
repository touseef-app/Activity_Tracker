package com.example.weatec.features.system_rules.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.system_rules.data.RuleComment
import com.example.weatec.features.system_rules.data.RuleType
import com.example.weatec.features.system_rules.data.api.GetRuleCommentsRequest
import com.example.weatec.features.system_rules.domain.repository.RulesRepository

class GetRuleCommentsUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(request: GetRuleCommentsRequest): Result<PaginationResponse<List<RuleComment>>> {
        return repository.getRuleComments(request)
    }
}