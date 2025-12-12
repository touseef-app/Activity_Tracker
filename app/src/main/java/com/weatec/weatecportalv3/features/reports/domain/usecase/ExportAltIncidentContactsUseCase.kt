package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository
import okhttp3.ResponseBody

class ExportAltIncidentContactsUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(order: String?): Result<ResponseBody> {
        return repository.exportAltIncidentContacts(order)
    }
}