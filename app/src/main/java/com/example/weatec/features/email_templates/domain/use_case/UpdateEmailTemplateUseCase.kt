package com.example.weatec.features.email_templates.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.email_templates.domain.repository.EmailTemplatesRepository


class UpdateEmailTemplateUseCase(private val repository: EmailTemplatesRepository) {

    suspend operator fun invoke(template: EmailTemplate): Result<NoData> {
        return repository.updateEmailTemplate(template)
    }

}