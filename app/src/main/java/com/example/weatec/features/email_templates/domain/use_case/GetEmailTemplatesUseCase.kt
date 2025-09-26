package com.example.weatec.features.email_templates.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringResponse
import com.example.weatec.features.device_high_scoring.domain.repository.DeviceHighScoringRepository
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.email_templates.data.api.GetEmailTemplatesRequest
import com.example.weatec.features.email_templates.domain.repository.EmailTemplatesRepository

class GetEmailTemplatesUseCase(private val repository: EmailTemplatesRepository) {

    suspend operator fun invoke(request: GetEmailTemplatesRequest): Result<PaginationResponse<List<EmailTemplate>>> {
        return repository.getEmailTemplates(request)
    }

}