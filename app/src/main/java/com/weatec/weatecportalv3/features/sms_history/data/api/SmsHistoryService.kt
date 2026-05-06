package com.weatec.weatecportalv3.features.sms_history.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.GetImageBrowserlessRequest
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistory
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistoryRequest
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

interface SmsHistoryService {

    @POST(EndPoint.SMS_HISTORY)
    suspend fun getSmsHistory(
        @Body body: SmsHistoryRequest
    ): Response<ApiResponse<PaginationResponse<List<SmsHistory>>>>


    private object EndPoint {
        const val SMS_HISTORY = "sms_history/filter"
    }
}