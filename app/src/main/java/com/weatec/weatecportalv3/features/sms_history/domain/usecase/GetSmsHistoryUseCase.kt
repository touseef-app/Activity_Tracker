package com.weatec.weatecportalv3.features.sms_history.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistory
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistoryRequest
import com.weatec.weatecportalv3.features.sms_history.domain.repository.SmsHistoryRepository

class GetSmsHistoryUseCase(private val repository: SmsHistoryRepository) {

    suspend operator fun invoke(body: SmsHistoryRequest): Result<PaginationResponse<List<SmsHistory>>> {
        return repository.getSmsHistory(body)
    }
}