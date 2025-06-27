package com.example.weatec.features.settings.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.settings.data.api.SettingsService
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class SettingsRepositoryImpl(
    private val context: Context,
    private val service: SettingsService
) : SettingsRepository, BaseRepository(context = context) {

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

    override suspend fun getNewAppEmailSetting(id: Int): Result<NewAppEmailSetting> {
        return getResult(
            apiCall = { service.getNewAppEmailSetting(id) },
            mapper = { it.data.firstOrNull() ?: NewAppEmailSetting() }
        )
    }

    override suspend fun updateNewAppEmailSetting(params: NewAppEmailSetting): Result<NoData> {
        return getResult(
            apiCall = { service.updateNewAppEmailSetting(params.id ?: 0, params) },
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