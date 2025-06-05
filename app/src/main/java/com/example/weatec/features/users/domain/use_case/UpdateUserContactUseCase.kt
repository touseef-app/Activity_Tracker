package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.domain.repository.UsersRepository

class UpdateUserContactUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(activeYN: String, contactId: Int, refContactTypeCd: String, userId: String): Result<String> {
        return usersRepository
            .updateUserContact(
                activeYN = activeYN,
                contactId = contactId,
                refContactTypeCd = refContactTypeCd,
                userId = userId
            )
    }
}