package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository
import com.weatec.weatecportalv3.features.system_rules.data.Rule


class GetGroupRulesUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(groupId: Int): Result<List<Rule>> {
        return repository.getGroupRules(groupId)
    }
}