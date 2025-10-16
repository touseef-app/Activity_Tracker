package com.weatec.weatecportalv3.features.contacts.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository

class DeleteContactUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(contactId: Int): Result<NoData> {
        return repository.deleteContact(contactId)
    }
}