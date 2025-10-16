package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class RelocateUserUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int, congregation: Int?, type: String?): Result<String> {
        return usersRepository.relocateUser( userId = userId, congregation = congregation, type = type )
    }
}