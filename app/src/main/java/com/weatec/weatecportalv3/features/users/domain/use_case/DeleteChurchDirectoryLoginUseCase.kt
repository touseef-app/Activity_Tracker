package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class DeleteChurchDirectoryLoginUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int): Result<String> {
        return usersRepository.deleteChurchDirectoryLogin(userId = userId)
    }
}