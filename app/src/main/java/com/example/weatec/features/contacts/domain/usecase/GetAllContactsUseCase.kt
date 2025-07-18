package com.example.weatec.features.contacts.domain.usecase

import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.domain.repository.ContactsRepository

class GetAllContactsUseCase(private val repository: ContactsRepository) {

    suspend operator fun invoke(order: String, pagination: Boolean): Result<List<Contact>> {
        return repository.getAllContacts(order = order, pagination = pagination)
    }
}