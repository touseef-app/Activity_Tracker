package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class GetAltIncidentContactsUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(order: String?, pagination: Boolean, export: String?): Result<List<Contact>> {
        return repository.getAltIncidentContacts(order, pagination, export)
    }
}