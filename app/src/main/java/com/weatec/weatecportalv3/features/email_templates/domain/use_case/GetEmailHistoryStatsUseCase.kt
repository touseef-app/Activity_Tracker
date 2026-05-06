package com.weatec.weatecportalv3.features.email_templates.domain.use_case

import com.weatec.weatecportalv3.features.email_templates.data.EmailHistoryStats
import com.weatec.weatecportalv3.features.email_templates.domain.repository.EmailTemplatesRepository

class GetEmailHistoryStatsUseCase(private val repository: EmailTemplatesRepository) {

    suspend operator fun invoke(): Result<EmailHistoryStats> {
        return repository.getEmailHistoryStats()
    }

}