package com.weatec.weatecportalv3.features.system_rules.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRulesRequest
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository

class GetRulesUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(request: GetRulesRequest): Result<PaginationResponse<List<Rule>>> {
        return repository.getRules(request)
    }
}