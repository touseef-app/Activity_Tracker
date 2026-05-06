package com.weatec.weatecportalv3.features.email_templates.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistory
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistoryStats
import com.weatec.weatecportalv3.features.email_templates.data.EmailTemplate
import com.weatec.weatecportalv3.features.email_templates.data.api.GetEmailHistoryRequest
import com.weatec.weatecportalv3.features.email_templates.data.api.GetEmailTemplatesRequest


interface EmailTemplatesRepository {

    suspend fun getEmailTemplates(request: GetEmailTemplatesRequest): Result<PaginationResponse<List<EmailTemplate>>>

    suspend fun deleteEmailTemplate(id: Int): Result<NoData>

    suspend fun updateEmailTemplate(template: EmailTemplate): Result<NoData>

    suspend fun getEmailHistory(request: GetEmailHistoryRequest): Result<PaginationResponse<List<EmailHistory>>>

    suspend fun getEmailHistoryStats(): Result<EmailHistoryStats>

}