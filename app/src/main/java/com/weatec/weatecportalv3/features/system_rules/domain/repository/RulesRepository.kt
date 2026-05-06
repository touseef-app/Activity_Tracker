package com.weatec.weatecportalv3.features.system_rules.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.system_rules.data.GetSiteRulesRequest
import com.weatec.weatecportalv3.features.system_rules.data.SiteRulesData
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.system_rules.data.RuleComment
import com.weatec.weatecportalv3.features.system_rules.data.RuleType
import com.weatec.weatecportalv3.features.system_rules.data.RuleUpdateRequest
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRuleCommentsRequest
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRulesRequest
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

    suspend fun getSiteRules(request: GetSiteRulesRequest): Result<SiteRulesData>

}