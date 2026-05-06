package com.weatec.weatecportalv3.features.sms_history.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.sms_history.data.api.SmsHistoryService
import com.weatec.weatecportalv3.features.sms_history.domain.repository.SmsHistoryRepository

class SmsHistoryRepositoryImpl(
    private val context: Context,
    private val service: SmsHistoryService
) : SmsHistoryRepository, BaseRepository(context = context) {

    override suspend fun getSmsHistory(body: SmsHistoryRequest): Result<PaginationResponse<List<SmsHistory>>> {
        return getResult(
            apiCall = { service.getSmsHistory(body) },
            mapper = { it.data }
        )
    }

}