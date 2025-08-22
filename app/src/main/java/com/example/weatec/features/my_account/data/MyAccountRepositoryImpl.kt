package com.example.weatec.features.my_account.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.core.data.DropdownItem
import com.example.weatec.features.my_account.data.api.MyAccountService
import com.example.weatec.features.my_account.data.api.UpdateMyDetailsRequest
import com.example.weatec.features.my_account.data.api.UpdateUserDevicesCountRequest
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

    override suspend fun updateUserDetails(params: UpdateMyDetailsRequest): Result<NoData> {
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

    override suspend fun getMyContacts(userId: Int): Result<List<Contact>> {
        return getResult(
            apiCall = { service.getMyContacts(userId) },
            mapper = {
                it.data.data?.firstOrNull()?.contacts ?: emptyList()
            })
    }

    override suspend fun getUserDevicesCount(userId: Int): Result<Int> {
        return getResult(
            apiCall = { service.getUserDevicesCount(userId) },
            mapper = { it.data.count ?: -1 }
        )
    }

    override suspend fun updateUserDevicesCount(userId: Int, count: Int): Result<String> {
        return getResult(
            apiCall = { service.updateUserDevicesCount(
                userId = userId,
                body = UpdateUserDevicesCountRequest(count = count)
            ) },
            mapper = { it.message }
        )
    }

}