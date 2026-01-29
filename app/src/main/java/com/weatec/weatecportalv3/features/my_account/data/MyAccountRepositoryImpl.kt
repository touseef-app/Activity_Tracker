package com.weatec.weatecportalv3.features.my_account.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.my_account.data.api.MyAccountService
import com.weatec.weatecportalv3.features.my_account.data.api.UpdateMyDetailsRequest
import com.weatec.weatecportalv3.features.my_account.data.api.UpdateUserDevicesCountRequest
import com.weatec.weatecportalv3.features.my_account.data.api.UserDevicesCountResponse
import com.weatec.weatecportalv3.features.my_account.domain.repository.MyAccountRepository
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

    override suspend fun getUserDevicesCount(userId: Int): Result<UserDevicesCountResponse> {
        return getResult(
            apiCall = { service.getUserDevicesCount(userId) },
            mapper = { it.data }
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