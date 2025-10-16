package com.weatec.weatecportalv3.features.system_rules.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRuleCommentsRequest
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository

class CreateRuleCommentUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(request: GetRuleCommentsRequest): Result<NoData> {
        return repository.createRuleComments(request)
    }
}