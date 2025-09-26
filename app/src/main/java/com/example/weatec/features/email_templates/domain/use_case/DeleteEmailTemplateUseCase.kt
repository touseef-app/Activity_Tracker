package com.example.weatec.features.email_templates.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.email_templates.domain.repository.EmailTemplatesRepository


class DeleteEmailTemplateUseCase(private val repository: EmailTemplatesRepository) {

    suspend operator fun invoke(id: Int): Result<NoData> {
        return repository.deleteEmailTemplate(id)
    }

}