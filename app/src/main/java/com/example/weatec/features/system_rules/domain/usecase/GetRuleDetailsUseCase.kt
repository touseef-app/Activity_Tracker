package com.example.weatec.features.system_rules.domain.usecase

import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.features.system_rules.domain.repository.RulesRepository

class GetRuleDetailsUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(ruleId: Int): Result<Rule> {
        return repository.getRulesDetails(ruleId)
    }
}