package com.weatec.weatecportalv3.features.system_rules.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository

class DeleteRuleUseCase(private val repository: RulesRepository) {
    suspend operator fun invoke(request: Rule): Result<NoData> {
        return repository.deleteRule(request)
    }
}