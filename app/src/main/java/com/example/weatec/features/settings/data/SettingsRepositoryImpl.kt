package com.example.weatec.features.settings.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.data.RefLevel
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

    override suspend fun getRefLevel(level: String): Result<RefLevel> {
        return getResult(
            apiCall = { service.getRefLevel(level) },
            mapper = { it.data.firstOrNull() ?: RefLevel() }
        )
    }

    override suspend fun getRefLevels(): Result<List<RefLevel>> {
        return getResult(
            apiCall = { service.getRefLevels() },
            mapper = { it.data }
        )
    }

    override suspend fun updateRefLevelDetails(params: RefLevel): Result<NoData> {
        return getResult(
            apiCall = { service.updateRefLevel(params.levelCd ?: "", params) },
            mapper = { it.data }
        )
    }

    override suspend fun getRefCategoryLevel(level: String): Result<RefCategoryLevel> {
        return getResult(
            apiCall = { service.getRefCategoryLevel(level) },
            mapper = { it.data.firstOrNull() ?: RefCategoryLevel() }
        )
    }

    override suspend fun updateRefCategoryLevelDetails(params: RefCategoryLevel): Result<NoData> {
        return getResult(
            apiCall = { service.updateRefCategoryLevel(params.categoryLevelCD ?: "", params) },
            mapper = { it.data }
        )
    }

    override suspend fun getCategoryLevels(): Result<List<RefCategoryLevel>> {
        return getResult(
            apiCall = { service.getCategoryLevels() },
            mapper = {
                it.data
            })
    }

    override suspend fun getScoreAdjustmentReasons(): Result<List<ScoreAdjustmentReason>> {
        return getResult(
            apiCall = { service.getScoreAdjustmentReasons() },
            mapper = { it.data }
        )
    }

    override suspend fun getScoreAdjustmentFlags(): Result<List<ScoreAdjustmentFlag>> {
        return getResult(
            apiCall = { service.getScoreAdjustmentFlags() },
            mapper = { it.data }
        )
    }

    override suspend fun createScoreAdjustmentReason(params: ScoreAdjustmentReason): Result<NoData> {
        return getResult(
            apiCall = { service.createScoreAdjustmentReason(params) },
            mapper = { it.data }
        )
    }

    override suspend fun getScoreAdjustmentReason(reasonId: Int): Result<ScoreAdjustmentReason> {
        return getResult(
            apiCall = { service.getScoreAdjustmentReason(reasonId) },
            mapper = { it.data.firstOrNull() ?: ScoreAdjustmentReason() }
        )
    }

    override suspend fun deleteScoreAdjustmentReason(reasonId: Int): Result<NoData> {
        return getResult(
            apiCall = { service.deleteScoreAdjustmentReason(reasonId) },
            mapper = { it.data }
        )
    }

    override suspend fun updateScoreAdjustmentReason(params: ScoreAdjustmentReason): Result<NoData> {
        return getResult(
            apiCall = { service.updateRScoreAdjustmentReason(params.reasonId ?: 0, params) },
            mapper = { it.data }
        )
    }
}