package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.roles.data.Role
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetRolesUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(pagination: Boolean): Result<List<Role>> {
        return usersRepository.getRoles(pagination)
    }
}