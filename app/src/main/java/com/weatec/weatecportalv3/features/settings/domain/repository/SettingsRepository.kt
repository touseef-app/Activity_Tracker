package com.weatec.weatecportalv3.features.settings.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.settings.data.ContactType
import com.weatec.weatecportalv3.features.settings.data.HeaderLink
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.settings.data.RefLevel
import com.weatec.weatecportalv3.features.settings.data.ModuleSetting
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentFlag
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentReason
import com.weatec.weatecportalv3.features.settings.data.UnacceptableIncidentSetting
import com.weatec.weatecportalv3.features.settings.data.api.GetSettingsRequest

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

    suspend fun getScoreAdjustmentFlags():Result<List<ScoreAdjustmentFlag>>

    suspend fun createScoreAdjustmentFlag(params: ScoreAdjustmentFlag):Result<NoData>

    suspend fun getScoreAdjustmentFlag(flagId: Int): Result<ScoreAdjustmentFlag>

    suspend fun deleteScoreAdjustmentFlag(flagId: Int): Result<NoData>

    suspend fun updateScoreAdjustmentFlag(params: ScoreAdjustmentFlag): Result<NoData>

    suspend fun getScoreAdjustmentReasons():Result<List<ScoreAdjustmentReason>>

    suspend fun createScoreAdjustmentReason(params: ScoreAdjustmentReason):Result<NoData>

    suspend fun getScoreAdjustmentReason(reasonId: Int): Result<ScoreAdjustmentReason>

    suspend fun deleteScoreAdjustmentReason(reasonId: Int): Result<NoData>

    suspend fun updateScoreAdjustmentReason(params: ScoreAdjustmentReason): Result<NoData>

    suspend fun getContactTypes():Result<List<ContactType>>

    suspend fun getContactType(type: String): Result<ContactType>

    suspend fun updateContactType(params: ContactType): Result<NoData>

    suspend fun getHeaderLinks():Result<List<HeaderLink>>

    suspend fun getHeaderLink(id: Int): Result<HeaderLink>

    suspend fun updateHeaderLink(params: HeaderLink): Result<NoData>

    suspend fun createHeaderLink(params: HeaderLink): Result<NoData>

    suspend fun deleteHeaderLink(id: Int): Result<String>
}