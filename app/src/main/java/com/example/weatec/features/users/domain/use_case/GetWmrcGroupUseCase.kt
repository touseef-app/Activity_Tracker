package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.api.WmrcGroupData
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetWmrcGroupUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(id: Int): Result<List<WmrcGroupData>> {
        return usersRepository.getWmrcGroup(id)
    }
}