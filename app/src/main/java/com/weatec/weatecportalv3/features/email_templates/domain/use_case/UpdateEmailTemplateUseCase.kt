package com.weatec.weatecportalv3.features.email_templates.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.email_templates.data.EmailTemplate
import com.weatec.weatecportalv3.features.email_templates.domain.repository.EmailTemplatesRepository


class UpdateEmailTemplateUseCase(private val repository: EmailTemplatesRepository) {

    suspend operator fun invoke(template: EmailTemplate): Result<NoData> {
        return repository.updateEmailTemplate(template)
    }

}