package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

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