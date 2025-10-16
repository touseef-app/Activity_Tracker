package com.weatec.weatecportalv3.features.email_templates.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.email_templates.data.api.EmailTemplatesService
import com.weatec.weatecportalv3.features.email_templates.data.api.GetEmailTemplatesRequest
import com.weatec.weatecportalv3.features.email_templates.domain.repository.EmailTemplatesRepository


class EmailTemplatesRepositoryImpl(
    private val context: Context,
    private val service: EmailTemplatesService
) : EmailTemplatesRepository, BaseRepository(context = context) {

    override suspend fun getEmailHistory(request: GetEmailTemplatesRequest): Result<PaginationResponse<List<EmailHistory>>> {
        return getResult(
            apiCall = {
                service.getEmailHistory(
                    perPage = request.perPage,
                    page = request.currentPage,
                )
            },
            mapper = { it.data }
        )
    }

    override suspend fun getEmailTemplates(request: GetEmailTemplatesRequest): Result<PaginationResponse<List<EmailTemplate>>> {
        return getResult(
            apiCall = {
                service.getEmailTemplates(
                    perPage = request.perPage,
                    page = request.currentPage,
                )
            },
            mapper = { it.data }
        )
    }

    override suspend fun deleteEmailTemplate(id: Int): Result<NoData> {
        return getResult(
            apiCall = {
                service.deleteEmailTemplate(id)
            },
            mapper = { it.data }
        )
    }

    override suspend fun updateEmailTemplate(template: EmailTemplate): Result<NoData> {
        return getResult(
            apiCall = {
                if (template.id != null) {
                    service.updateEmailTemplate(template.id, template)
                } else {
                    service.createEmailTemplate(template)
                }
            },
            mapper = { it.data }
        )
    }

}