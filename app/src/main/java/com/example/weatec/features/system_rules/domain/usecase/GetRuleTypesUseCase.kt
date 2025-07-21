package com.example.weatec.features.system_rules.domain.usecase

import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.domain.repository.ReportsRepository
import com.example.weatec.features.system_rules.data.RuleType
import com.example.weatec.features.system_rules.domain.repository.RulesRepository

class GetRuleTypesUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(): Result<List<RuleType>> {
        return repository.getRulesTypes()
    }
}