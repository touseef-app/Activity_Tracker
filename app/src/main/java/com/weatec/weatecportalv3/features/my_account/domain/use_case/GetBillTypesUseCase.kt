package com.weatec.weatecportalv3.features.my_account.domain.use_case

import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.my_account.domain.repository.MyAccountRepository


class GetBillTypesUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(): Result<List<DropdownItem>> {
        return repository.getBillTypes()
    }
}