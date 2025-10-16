package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class RemoveUserContactUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(contactId: Int, refContactTypeCd: String, userId: String): Result<String> {
        return usersRepository
            .removeUserContact(
                contactId = contactId,
                refContactTypeCd = refContactTypeCd,
                userId = userId
            )
    }
}