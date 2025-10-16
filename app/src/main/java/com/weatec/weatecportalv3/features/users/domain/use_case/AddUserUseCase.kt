package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.users.data.api.AddUserRequest
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class AddUserUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(request: AddUserRequest): Result<NoData> {
        return usersRepository.addUser(request)
    }
}