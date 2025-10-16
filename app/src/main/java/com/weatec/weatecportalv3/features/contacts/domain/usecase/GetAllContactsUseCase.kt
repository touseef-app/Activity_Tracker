package com.weatec.weatecportalv3.features.contacts.domain.usecase

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository

class GetAllContactsUseCase(private val repository: ContactsRepository) {

    suspend operator fun invoke(order: String, pagination: Boolean): Result<List<Contact>> {
        return repository.getAllContacts(order = order, pagination = pagination)
    }
}