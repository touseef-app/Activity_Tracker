package com.example.weatec.features.email_templates.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.email_templates.data.EmailHistory
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.email_templates.data.api.GetEmailTemplatesRequest


interface EmailTemplatesRepository {

    suspend fun getEmailTemplates(request: GetEmailTemplatesRequest): Result<PaginationResponse<List<EmailTemplate>>>

    suspend fun deleteEmailTemplate(id: Int): Result<NoData>

    suspend fun updateEmailTemplate(template: EmailTemplate): Result<NoData>

    suspend fun getEmailHistory(request: GetEmailTemplatesRequest): Result<PaginationResponse<List<EmailHistory>>>

}