package com.weatec.weatecportalv3.features.email_templates.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.email_templates.domain.repository.EmailTemplatesRepository


class DeleteEmailTemplateUseCase(private val repository: EmailTemplatesRepository) {

    suspend operator fun invoke(id: Int): Result<NoData> {
        return repository.deleteEmailTemplate(id)
    }

}