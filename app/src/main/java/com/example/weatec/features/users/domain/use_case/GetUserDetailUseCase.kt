package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.api.UserDetails
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetUserDetailUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int, primaryCongregation: String): Result<List<UserDetails>> {
        return usersRepository.getUserDetail(userId = userId, primaryCongregation = primaryCongregation)
    }
}