package com.example.weatec.features.my_account.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.User
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.my_account.data.api.UpdateUserDetailsRequest

interface MyAccountRepository {

    suspend fun getUserDetails(userId: Int): Result<User>

    suspend fun updateUserDetails(params: UpdateUserDetailsRequest): Result<NoData>

    suspend fun getBillTypes(): Result<List<DropdownItem>>

}