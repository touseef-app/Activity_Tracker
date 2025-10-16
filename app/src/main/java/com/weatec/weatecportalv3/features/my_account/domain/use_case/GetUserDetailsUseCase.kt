package com.weatec.weatecportalv3.features.my_account.domain.use_case

import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.my_account.domain.repository.MyAccountRepository


class GetUserDetailsUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(userId: Int): Result<User> {
        return repository.getUserDetails(userId)
    }
}