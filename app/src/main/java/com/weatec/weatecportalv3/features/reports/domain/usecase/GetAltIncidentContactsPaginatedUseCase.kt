package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetAltIncidentContactsPaginatedUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(order: String?, export: String?, page: Int, perPage: Int): Result<PaginationResponse<List<Contact>>> {
        return repository.getAltIncidentContactsPaginated(order, export, page = page, perPage = perPage)
    }
}