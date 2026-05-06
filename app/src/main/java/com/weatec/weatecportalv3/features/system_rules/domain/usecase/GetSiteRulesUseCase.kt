package com.weatec.weatecportalv3.features.system_rules.domain.usecase

import com.weatec.weatecportalv3.features.system_rules.data.GetSiteRulesRequest
import com.weatec.weatecportalv3.features.system_rules.data.SiteRulesData
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRulesRequest
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository

class GetSiteRulesUseCase(private val repository: RulesRepository) {

    suspend operator fun invoke(request: GetSiteRulesRequest): Result<SiteRulesData> {
        return repository.getSiteRules(request)
    }
}