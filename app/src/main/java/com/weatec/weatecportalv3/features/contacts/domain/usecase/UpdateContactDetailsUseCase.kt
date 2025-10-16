package com.weatec.weatecportalv3.features.contacts.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository


class UpdateContactDetailsUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(contact: Contact): Result<NoData> {
        return repository.updateContactDetails(contact)
    }
}