package com.weatec.weatecportalv3.features.system_rules.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.system_rules.data.RuleComment
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRuleCommentsRequest
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository

class GetRuleCommentsUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(request: GetRuleCommentsRequest): Result<PaginationResponse<List<RuleComment>>> {
        return repository.getRuleComments(request)
    }
}