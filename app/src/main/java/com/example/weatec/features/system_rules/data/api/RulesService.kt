package com.example.weatec.features.system_rules.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.system_rules.data.RuleType
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RulesService {

    @GET(EndPoint.GET_RULE_TYPES)
    suspend fun getRuleTypes(): Response<ApiResponse<List<RuleType>>>

    @POST(EndPoint.GET_RULES)
    suspend fun getRules(@Body body: GetRulesRequest): Response<ApiResponse<PaginationResponse<List<Rule>>>>

    private object EndPoint {
        const val GET_RULES = "rules/filter"
        const val GET_RULE_TYPES = "rule_type?pagination=false"
    }
}