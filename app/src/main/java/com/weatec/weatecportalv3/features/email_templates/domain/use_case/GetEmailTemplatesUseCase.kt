package com.weatec.weatecportalv3.features.email_templates.domain.use_case

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.email_templates.data.EmailTemplate
import com.weatec.weatecportalv3.features.email_templates.data.api.GetEmailTemplatesRequest
import com.weatec.weatecportalv3.features.email_templates.domain.repository.EmailTemplatesRepository

class GetEmailTemplatesUseCase(private val repository: EmailTemplatesRepository) {

    suspend operator fun invoke(request: GetEmailTemplatesRequest): Result<PaginationResponse<List<EmailTemplate>>> {
        return repository.getEmailTemplates(request)
    }

}