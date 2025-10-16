package com.weatec.weatecportalv3.features.system_rules.domain.usecase

import com.weatec.weatecportalv3.features.system_rules.data.RuleType
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository

class GetRuleTypesUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(): Result<List<RuleType>> {
        return repository.getRulesTypes()
    }
}