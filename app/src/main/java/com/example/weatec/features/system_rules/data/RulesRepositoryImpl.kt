package com.example.weatec.features.system_rules.data

import android.content.Context
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.system_rules.data.api.GetRulesRequest
import com.example.weatec.features.system_rules.data.api.RulesService
import com.example.weatec.features.system_rules.domain.repository.RulesRepository


class RulesRepositoryImpl(
    private val context: Context,
    private val service: RulesService
) : RulesRepository, BaseRepository(context = context) {

    override suspend fun getRulesTypes(): Result<List<RuleType>> {
        return getResult(
            apiCall = { service.getRuleTypes() },
            mapper = { it.data }
        )
    }

    override suspend fun getRules(request: GetRulesRequest): Result<PaginationResponse<List<Rule>>> {
        return getResult(
            apiCall = { service.getRules(request) },
            mapper = { it.data }
        )
    }

}