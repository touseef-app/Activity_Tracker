package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository
import java.io.File

class SendEmailUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(file: File, email: String, reportTitle: String): Result<String> {
        return repository.sendEmail(file, email, reportTitle)
    }
}