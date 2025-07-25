package com.example.weatec.features.system_rules.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.system_rules.data.RuleComment
import com.example.weatec.features.system_rules.data.RuleType
import com.example.weatec.features.system_rules.data.api.GetRuleCommentsRequest
import com.example.weatec.features.system_rules.domain.repository.RulesRepository

class CreateRuleCommentUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(request: GetRuleCommentsRequest): Result<NoData> {
        return repository.createRuleComments(request)
    }
}