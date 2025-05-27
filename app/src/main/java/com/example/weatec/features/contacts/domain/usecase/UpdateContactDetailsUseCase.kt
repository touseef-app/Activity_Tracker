package com.example.weatec.features.contacts.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.domain.repository.ContactsRepository


class UpdateContactDetailsUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(contact: Contact): Result<NoData> {
        return repository.updateContactDetails(contact)
    }
}