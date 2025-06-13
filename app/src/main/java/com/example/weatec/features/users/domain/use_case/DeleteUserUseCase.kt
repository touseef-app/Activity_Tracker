package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.domain.repository.UsersRepository

class DeleteUserUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int): Result<String> {
        return usersRepository.deleteUser( userId = userId)
    }
}