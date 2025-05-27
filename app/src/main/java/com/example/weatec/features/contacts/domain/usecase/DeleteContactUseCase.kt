package com.example.weatec.features.contacts.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.domain.repository.ContactsRepository

class DeleteContactUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(contactId: Int): Result<NoData> {
        return repository.deleteContact(contactId)
    }
}