package com.example.weatec.features.my_account.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.my_account.data.api.MyAccountService
import com.example.weatec.features.my_account.data.api.UpdateUserDetailsRequest
import com.example.weatec.features.my_account.domain.repository.MyAccountRepository
import kotlin.collections.first


class MyAccountRepositoryImpl(
    private val context: Context,
    private val service: MyAccountService
) : MyAccountRepository, BaseRepository(context = context) {

    override suspend fun getUserDetails(userId: Int): Result<User> {
        return getResult(
            apiCall = { service.getUserDetails(userId) },
            mapper = {
                it.data.first()
            })
    }

    override suspend fun updateUserDetails(params: UpdateUserDetailsRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updateUserDetails(params.userId ?: -1, params) },
            mapper = {
                it.data
            })
    }

    override suspend fun getBillTypes(): Result<List<DropdownItem>> {
        return getResult(
            apiCall = { service.getBillTypes() },
            mapper = {
                it.data
            })
    }
}