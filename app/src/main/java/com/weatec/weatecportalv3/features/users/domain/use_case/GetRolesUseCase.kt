package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class GetRolesUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(pagination: Boolean): Result<List<Role>> {
        return usersRepository.getRoles(pagination)
    }
}