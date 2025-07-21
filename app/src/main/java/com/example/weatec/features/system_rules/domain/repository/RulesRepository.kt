package com.example.weatec.features.system_rules.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.system_rules.data.RuleType
import com.example.weatec.features.system_rules.data.api.GetRulesRequest

interface RulesRepository {

    suspend fun getRulesTypes(): Result<List<RuleType>>


    suspend fun getRules(request: GetRulesRequest): Result<PaginationResponse<List<Rule>>>

}