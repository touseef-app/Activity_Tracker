package com.weatec.weatecportalv3.features.system_rules.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.system_rules.data.RuleUpdateRequest
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository

class CreateRuleUseCase(private val repository: RulesRepository) {
    suspend operator fun invoke(request: RuleUpdateRequest): Result<NoData> {
        return repository.createRule(request)
    }
}