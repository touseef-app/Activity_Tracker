package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class GetAltIncidentContactsUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(order: String?, pagination: Boolean, export: String?): Result<List<Contact>> {
        return repository.getAltIncidentContacts(order, pagination, export)
    }
}