package com.example.weatec.features.settings.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.data.ModuleSetting
import com.example.weatec.features.settings.data.UnacceptableIncidentSetting
import com.example.weatec.features.settings.data.api.GetSettingsRequest

interface SettingsRepository {

    suspend fun getUnacceptableIncidentSetting(): Result<UnacceptableIncidentSetting>

    suspend fun updateUnacceptableIncidentSetting(params: UnacceptableIncidentSetting): Result<NoData>

    suspend fun getSettingDetails(id: Int): Result<ModuleSetting>

    suspend fun updateSettingDetails(params: ModuleSetting): Result<NoData>

    suspend fun getModules(): Result<List<String>>

    suspend fun getTypes(): Result<List<String>>

    suspend fun getSettingsList(params: GetSettingsRequest): Result<PaginationResponse<List<ModuleSetting>>>

    suspend fun getRefLevels():Result<List<RefLevel>>

    suspend fun getRefLevel(level: String): Result<RefLevel>

    suspend fun updateRefLevelDetails(params: RefLevel): Result<NoData>

    suspend fun getRefCategoryLevel(level: String): Result<RefCategoryLevel>

    suspend fun updateRefCategoryLevelDetails(params: RefCategoryLevel): Result<NoData>

    suspend fun getCategoryLevels(): Result<List<RefCategoryLevel>>
}