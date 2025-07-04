package com.example.weatec.features.my_account.domain.use_case

import com.example.weatec.core.data.api.User
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.my_account.domain.repository.MyAccountRepository


class GetBillTypesUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(): Result<List<DropdownItem>> {
        return repository.getBillTypes()
    }
}