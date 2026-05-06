package com.weatec.weatecportalv3.features.system_rules.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.system_rules.data.GetSiteRulesRequest
import com.weatec.weatecportalv3.features.system_rules.data.SiteRulesData
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.system_rules.data.RuleComment
import com.weatec.weatecportalv3.features.system_rules.data.RuleType
import com.weatec.weatecportalv3.features.system_rules.data.RuleUpdateRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface RulesService {

    @GET(EndPoint.GET_RULE_TYPES)
    suspend fun getRuleTypes(): Response<ApiResponse<List<RuleType>>>

    @POST(EndPoint.GET_RULES)
    suspend fun getRules(@Body body: GetRulesRequest): Response<ApiResponse<PaginationResponse<List<Rule>>>>

    @POST(EndPoint.UPDATE_RULE)
    suspend fun updateRule(@Path("rule_id") ruleId: Int, @Body body: RuleUpdateRequest): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.UPDATE_RULE)
    suspend fun deleteRule(@Path("rule_id") ruleId: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.CREATE_RULE)
    suspend fun createRule(@Body body: RuleUpdateRequest): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_RULE)
    suspend fun getRuleTypes(@Path("rule_id") ruleId: Int): Response<ApiResponse<List<Rule>>>

    @POST(EndPoint.GET_RULE_COMMENTS)
    suspend fun getRuleComments(@Body body: GetRuleCommentsRequest): Response<ApiResponse<PaginationResponse<List<RuleComment>>>>

    @POST(EndPoint.CREATE_RULE_COMMENT)
    suspend fun createRuleComments(@Body body: GetRuleCommentsRequest): Response<ApiResponse<NoData>>

    @POST(EndPoint.EXPORT_RULE)
    suspend fun exportRules(): Response<ResponseBody>

    @POST(EndPoint.CHECK_SITE)
    suspend fun checkSiteRules(@Body body: GetSiteRulesRequest): Response<ApiResponse<SiteRulesData>>

    private object EndPoint {
        const val GET_RULES = "rules/filter"
        const val GET_RULE_TYPES = "rule_type?pagination=false"
        const val GET_RULE = "rules/{rule_id}"
        const val GET_RULE_COMMENTS = "rule_comments/filter"
        const val CREATE_RULE_COMMENT = "rule_comments"
        const val CREATE_RULE = "rules"
        const val UPDATE_RULE = "rules/{rule_id}"
        const val EXPORT_RULE = "rules/export_rules"
        const val CHECK_SITE = "rules/check_site"
    }
}