package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.data.api.TempDivisionAccessResponse
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class GetTempDivisionUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int): Result<List<TempDivisionAccessResponse>> {
        return usersRepository.getTempDivision(userId = userId)
    }
}