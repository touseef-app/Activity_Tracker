package com.example.weatec.features.congregation_groups.domain.use_case

import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository
import com.example.weatec.features.system_rules.data.Rule


class GetGroupRulesUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(groupId: Int): Result<List<Rule>> {
        return repository.getGroupRules(groupId)
    }
}