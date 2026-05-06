package com.weatec.weatecportalv3.features.system_rules.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRuleCommentsRequest
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRulesRequest
import com.weatec.weatecportalv3.features.system_rules.data.api.RulesService
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository
import okhttp3.ResponseBody


class RulesRepositoryImpl(
    private val context: Context,
    private val service: RulesService
) : RulesRepository, BaseRepository(context = context) {

    override suspend fun createRule(request: RuleUpdateRequest): Result<NoData> {
        return getResult(
            apiCall = { service.createRule(request) },
            mapper = { it.data }
        )
    }

    override suspend fun deleteRule(request: Rule): Result<NoData> {
        return getResult(
            apiCall = { service.deleteRule(request.pointsRuleId ?: 0) },
            mapper = { it.data }
        )
    }

    override suspend fun updateRule(request: RuleUpdateRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updateRule(request.pointsRuleId ?: 0, request) },
            mapper = { it.data }
        )
    }

    override suspend fun createRuleComments(request: GetRuleCommentsRequest): Result<NoData> {
        return getResult(
            apiCall = { service.createRuleComments(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getRuleComments(request: GetRuleCommentsRequest): Result<PaginationResponse<List<RuleComment>>> {
        return getResult(
            apiCall = { service.getRuleComments(request) },
            mapper = { it.data }
        )
    }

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

    override suspend fun getRulesDetails(ruleId: Int): Result<Rule> {
        return getResult(
            apiCall = { service.getRuleTypes(ruleId) },
            mapper = { it.data.firstOrNull() ?: Rule() }
        )
    }

    //    override suspend fun exportRules(): Result<String?> {
//        return try {
//            val response = service.exportRules()
//            if (response.isSuccessful) {
//                val csvString = response.body()?.string()
//                Result.success(csvString)
//            } else {
//                Result.failure(Exception("Export failed: ${response.code()} ${response.message()}"))
//            }
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
    override suspend fun exportRules(): Result<ResponseBody> {
        return try {
            val response = service.exportRules()
            if (response.isSuccessful) {
                response.body()?.let { body ->
                    Result.success(body)
                } ?: Result.failure(Exception("Empty CSV body"))
            } else {
                Result.failure(Exception("Export failed: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSiteRules(request: GetSiteRulesRequest): Result<SiteRulesData> {
        return getResult(
            apiCall = { service.checkSiteRules(request) },
            mapper = { it.data }
        )
    }

}