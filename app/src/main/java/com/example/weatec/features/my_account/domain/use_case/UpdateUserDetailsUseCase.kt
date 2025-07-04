package com.example.weatec.features.my_account.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.User
import com.example.weatec.features.my_account.data.api.UpdateUserDetailsRequest
import com.example.weatec.features.my_account.domain.repository.MyAccountRepository


class UpdateUserDetailsUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(params: UpdateUserDetailsRequest): Result<NoData> {
        return repository.updateUserDetails(params)
    }
}