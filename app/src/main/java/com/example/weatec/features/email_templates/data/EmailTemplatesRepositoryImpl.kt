package com.example.weatec.features.email_templates.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringResponse
import com.example.weatec.features.email_templates.data.api.EmailTemplatesService
import com.example.weatec.features.email_templates.data.api.GetEmailTemplatesRequest
import com.example.weatec.features.email_templates.domain.repository.EmailTemplatesRepository


class EmailTemplatesRepositoryImpl(
    private val context: Context,
    private val service: EmailTemplatesService
) : EmailTemplatesRepository, BaseRepository(context = context) {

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

}