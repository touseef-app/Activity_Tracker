package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.ChurchDirectoryLogin
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetChurchDirectoryLoginsUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(
        userId: Int,
        order: String,
        pagination: String
    ): Result<List<ChurchDirectoryLogin>> {
        return usersRepository.getChurchDirectoryLogins(
            userId = userId,
            order = order,
            pagination = pagination
        )
    }
}