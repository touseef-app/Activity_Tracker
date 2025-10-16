package com.weatec.weatecportalv3.features.my_account.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.my_account.data.api.UpdateMyDetailsRequest
import com.weatec.weatecportalv3.features.my_account.domain.repository.MyAccountRepository


class UpdateUserDetailsUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(params: UpdateMyDetailsRequest): Result<NoData> {
        return repository.updateUserDetails(params)
    }
}