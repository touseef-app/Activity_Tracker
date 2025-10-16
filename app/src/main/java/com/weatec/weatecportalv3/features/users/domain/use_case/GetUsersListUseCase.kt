package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.users.data.api.GetUsersRequest
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class GetUsersListUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(request: GetUsersRequest): Result<List<User>>  {
        return usersRepository.getUserList(request)
    }
}