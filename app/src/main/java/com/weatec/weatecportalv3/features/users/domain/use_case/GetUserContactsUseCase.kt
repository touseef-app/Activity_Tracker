package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class GetUserContactsUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int, activeYN: String): Result<PaginationResponse<Map<ContactCategory, Contact>>> {
        return usersRepository.getUserContacts(userId = userId, activeYN = activeYN)
    }
}