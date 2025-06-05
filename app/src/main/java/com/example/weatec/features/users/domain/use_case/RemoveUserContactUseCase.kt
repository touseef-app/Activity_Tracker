package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.domain.repository.UsersRepository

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