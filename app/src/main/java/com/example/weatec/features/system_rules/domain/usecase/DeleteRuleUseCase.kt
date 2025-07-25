package com.example.weatec.features.system_rules.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.features.system_rules.domain.repository.RulesRepository

class DeleteRuleUseCase(private val repository: RulesRepository) {
    suspend operator fun invoke(request: Rule): Result<NoData> {
        return repository.deleteRule(request)
    }
}