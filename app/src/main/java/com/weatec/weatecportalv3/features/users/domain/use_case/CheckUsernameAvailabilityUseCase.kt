package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class CheckUsernameAvailabilityUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(username: String, userId: Int?): Result<String> {
        return usersRepository.checkUsernameAvailability( username = username, userId = userId)
    }
}