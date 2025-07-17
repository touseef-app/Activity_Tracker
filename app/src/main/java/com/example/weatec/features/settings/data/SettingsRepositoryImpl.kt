package com.example.weatec.features.settings.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.settings.data.api.GetSettingsRequest
import com.example.weatec.features.settings.data.api.SettingsService
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class SettingsRepositoryImpl(
    private val context: Context,
    private val service: SettingsService
) : SettingsRepository, BaseRepository(context = context) {

    override suspend fun getSettingsList(params: GetSettingsRequest): Result<PaginationResponse<List<ModuleSetting>>> {
        return getResult(
            apiCall = { service.getSettingList(params) },
            mapper = { it.data }
        )
    }

    override suspend fun getUnacceptableIncidentSetting(): Result<UnacceptableIncidentSetting> {
        return getResult(
            apiCall = { service.getUnacceptableIncidentSetting() },
            mapper = { it.data.firstOrNull() ?: UnacceptableIncidentSetting() }
        )
    }

    override suspend fun updateUnacceptableIncidentSetting(params: UnacceptableIncidentSetting): Result<NoData> {
        return getResult(
            apiCall = { service.updateUnacceptableIncidentSetting(params) },
            mapper = { it.data }
        )
    }

    override suspend fun getSettingDetails(id: Int): Result<ModuleSetting> {
        return getResult(
            apiCall = { service.getSettingDetails(id) },
            mapper = { it.data.firstOrNull() ?: ModuleSetting() }
        )
    }

    override suspend fun updateSettingDetails(params: ModuleSetting): Result<NoData> {
        return getResult(
            apiCall = { service.updateSettingDetails(params.id ?: 0, params) },
            mapper = { it.data }
        )
    }

    override suspend fun getModules(): Result<List<String>> {
        return getResult(
            apiCall = { service.getModules() },
            mapper = { it.data }
        )
    }

    override suspend fun getTypes(): Result<List<String>> {
        return getResult(
            apiCall = { service.getTypes() },
            mapper = { it.data }
        )
    }
}