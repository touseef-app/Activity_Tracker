package com.weatec.weatecportalv3.features.sms_history.domain.repository

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistory
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistoryRequest

interface SmsHistoryRepository {

    suspend fun getSmsHistory(body: SmsHistoryRequest): Result<PaginationResponse<List<SmsHistory>>>

}