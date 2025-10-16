package com.weatec.weatecportalv3.features.contacts.domain.usecase

import com.weatec.weatecportalv3.features.contacts.data.ContactLinkUser
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository


class GetContactLinkedUsersUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(contactId: Int): Result<List<ContactLinkUser>> {
        return repository.getContactLinkedUsers(contactId)
    }
}