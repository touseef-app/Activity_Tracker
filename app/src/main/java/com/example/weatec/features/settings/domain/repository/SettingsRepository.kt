package com.example.weatec.features.settings.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.NewAppEmailSetting
import com.example.weatec.features.settings.data.UnacceptableIncidentSetting

interface SettingsRepository {

    suspend fun getUnacceptableIncidentSetting(): Result<UnacceptableIncidentSetting>

    suspend fun updateUnacceptableIncidentSetting(params: UnacceptableIncidentSetting): Result<NoData>

    suspend fun getNewAppEmailSetting(id: Int): Result<NewAppEmailSetting>

    suspend fun updateNewAppEmailSetting(params: NewAppEmailSetting): Result<NoData>

    suspend fun getModules(): Result<List<String>>

    suspend fun getTypes(): Result<List<String>>

}