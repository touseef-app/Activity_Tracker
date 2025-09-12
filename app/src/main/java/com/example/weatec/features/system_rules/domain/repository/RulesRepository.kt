package com.example.weatec.features.system_rules.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.system_rules.data.RuleComment
import com.example.weatec.features.system_rules.data.RuleType
import com.example.weatec.features.system_rules.data.RuleUpdateRequest
import com.example.weatec.features.system_rules.data.api.GetRuleCommentsRequest
import com.example.weatec.features.system_rules.data.api.GetRulesRequest
import okhttp3.ResponseBody

interface RulesRepository {

    suspend fun getRulesTypes(): Result<List<RuleType>>

    suspend fun getRulesDetails(ruleId: Int): Result<Rule>

    suspend fun getRules(request: GetRulesRequest): Result<PaginationResponse<List<Rule>>>

    suspend fun getRuleComments(request: GetRuleCommentsRequest): Result<PaginationResponse<List<RuleComment>>>

    suspend fun createRuleComments(request: GetRuleCommentsRequest): Result<NoData>

    suspend fun updateRule(request: RuleUpdateRequest): Result<NoData>

    suspend fun createRule(request: RuleUpdateRequest): Result<NoData>

    suspend fun deleteRule(request: Rule): Result<NoData>

    suspend fun exportRules(): Result<ResponseBody>

}