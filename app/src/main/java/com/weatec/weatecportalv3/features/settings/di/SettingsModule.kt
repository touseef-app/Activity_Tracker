package com.weatec.weatecportalv3.features.settings.di

import android.content.Context
import com.weatec.weatecportalv3.features.settings.data.SettingsRepositoryImpl
import com.weatec.weatecportalv3.features.settings.data.api.SettingsService
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository
import com.weatec.weatecportalv3.features.settings.domain.usecase.CreateHeaderLinkUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.CreateScoreAdjustmentFlagUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.CreateScoreAdjustmentReasonUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.DeleteHeaderLinkUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.DeleteScoreAdjustmentFlagUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.DeleteScoreAdjustmentReasonUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetCategoryLevelsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetContactTypeUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetContactTypesUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetHeaderLinkUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetHeaderLinksUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetModulesUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetRefCategoryLevelDetailsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetRefLevelDetailsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetRefLevelsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetScoreAdjustmentFlagUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetScoreAdjustmentFlagsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetScoreAdjustmentReasonUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetScoreAdjustmentReasonsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetSettingDetailsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetSettingsListUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetTypesUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetUnacceptableIncidentSettingUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateContactTypeUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateHeaderLinkUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateRefCategoryLevelDetailsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateRefLevelDetailsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateScoreAdjustmentFlagUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateScoreAdjustmentReasonUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateSettingDetailsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateUnacceptableIncidentSettingUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named
import kotlin.jvm.java


@Module
@InstallIn(ViewModelComponent::class)
object SettingsModule {


    @Provides
    fun provideSettingsService(
        @Named("Retrofit") retrofit: Retrofit
    ): SettingsService {
        return retrofit.create(SettingsService::class.java)
    }


    @Provides
    fun provideSettingsRepository(
        @ApplicationContext context: Context,
        service: SettingsService
    ): SettingsRepository {
        return SettingsRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetUnacceptableIncidentSettingUseCase(repository: SettingsRepository): GetUnacceptableIncidentSettingUseCase {
        return GetUnacceptableIncidentSettingUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateUnacceptableIncidentSettingUseCase(repository: SettingsRepository): UpdateUnacceptableIncidentSettingUseCase {
        return UpdateUnacceptableIncidentSettingUseCase(repository = repository)
    }

    @Provides
    fun provideGetNewAppEmailSettingUseCase(repository: SettingsRepository): GetSettingDetailsUseCase {
        return GetSettingDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateNewAppEmailSettingUseCase(repository: SettingsRepository): UpdateSettingDetailsUseCase {
        return UpdateSettingDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetModulesUseCase(repository: SettingsRepository): GetModulesUseCase {
        return GetModulesUseCase(repository = repository)
    }

    @Provides
    fun provideGetTypesUseCase(repository: SettingsRepository): GetTypesUseCase {
        return GetTypesUseCase(repository = repository)
    }

    @Provides
    fun provideGetSettingsListUseCase(repository: SettingsRepository): GetSettingsListUseCase {
        return GetSettingsListUseCase(repository = repository)
    }

    @Provides
    fun provideGetRefLevelsUseCase(repository: SettingsRepository): GetRefLevelsUseCase {
        return GetRefLevelsUseCase(repository)
    }

    @Provides
    fun provideUpdateRefLevelDetailsUseCase(repository: SettingsRepository): UpdateRefLevelDetailsUseCase {
        return UpdateRefLevelDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetRefLevelDetailsUseCase(repository: SettingsRepository): GetRefLevelDetailsUseCase {
        return GetRefLevelDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateRefCategoryLevelDetailsUseCase(repository: SettingsRepository): UpdateRefCategoryLevelDetailsUseCase {
        return UpdateRefCategoryLevelDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetRefCategoryLevelDetailsUseCase(repository: SettingsRepository): GetRefCategoryLevelDetailsUseCase {
        return GetRefCategoryLevelDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetCategoryLevelsUseCase(repository: SettingsRepository): GetCategoryLevelsUseCase {
        return GetCategoryLevelsUseCase(repository = repository)
    }

    @Provides
    fun provideGetScoreAdjustmentFlagsUseCase(repository: SettingsRepository): GetScoreAdjustmentFlagsUseCase {
        return GetScoreAdjustmentFlagsUseCase(repository)
    }

    @Provides
    fun provideGetScoreAdjustmentReasonsUseCase(repository: SettingsRepository): GetScoreAdjustmentReasonsUseCase {
        return GetScoreAdjustmentReasonsUseCase(repository)
    }

    @Provides
    fun provideCreateScoreAdjustmentReasonUseCase(repository: SettingsRepository): CreateScoreAdjustmentReasonUseCase {
        return CreateScoreAdjustmentReasonUseCase(repository)
    }

    @Provides
    fun provideGetScoreAdjustmentReasonUseCase(repository: SettingsRepository): GetScoreAdjustmentReasonUseCase {
        return GetScoreAdjustmentReasonUseCase(repository)
    }

    @Provides
    fun provideDeleteScoreAdjustmentReasonUseCase(repository: SettingsRepository): DeleteScoreAdjustmentReasonUseCase {
        return DeleteScoreAdjustmentReasonUseCase(repository)
    }

    @Provides
    fun provideUpdateScoreAdjustmentReasonUseCase(repository: SettingsRepository): UpdateScoreAdjustmentReasonUseCase {
        return UpdateScoreAdjustmentReasonUseCase(repository)
    }

    @Provides
    fun provideGetContactTypesUseCase(repository: SettingsRepository): GetContactTypesUseCase {
        return GetContactTypesUseCase(repository)
    }

    @Provides
    fun provideGetContactTypeUseCase(repository: SettingsRepository): GetContactTypeUseCase {
        return GetContactTypeUseCase(repository)
    }

    @Provides
    fun provideUpdateContactTypeUseCase(repository: SettingsRepository): UpdateContactTypeUseCase {
        return UpdateContactTypeUseCase(repository)
    }

    @Provides
    fun provideGetHeaderLinksUseCase(repository: SettingsRepository): GetHeaderLinksUseCase {
        return GetHeaderLinksUseCase(repository)
    }

    @Provides
    fun provideGetHeaderLinkUseCase(repository: SettingsRepository): GetHeaderLinkUseCase {
        return GetHeaderLinkUseCase(repository)
    }

    @Provides
    fun provideUpdateHeaderLinkUseCase(repository: SettingsRepository): UpdateHeaderLinkUseCase {
        return UpdateHeaderLinkUseCase(repository)
    }

    @Provides
    fun provideCreateHeaderLinkUseCase(repository: SettingsRepository): CreateHeaderLinkUseCase {
        return CreateHeaderLinkUseCase(repository)
    }

    @Provides
    fun provideDeleteScoreAdjustmentFlagUseCase(repository: SettingsRepository): DeleteScoreAdjustmentFlagUseCase {
        return DeleteScoreAdjustmentFlagUseCase(repository)
    }

    @Provides
    fun provideCreateScoreAdjustmentFlagUseCase(repository: SettingsRepository): CreateScoreAdjustmentFlagUseCase {
        return CreateScoreAdjustmentFlagUseCase(repository)
    }

    @Provides
    fun provideGetScoreAdjustmentFlagUseCase(repository: SettingsRepository): GetScoreAdjustmentFlagUseCase {
        return GetScoreAdjustmentFlagUseCase(repository)
    }

    @Provides
    fun provideUpdateScoreAdjustmentFlagUseCase(repository: SettingsRepository): UpdateScoreAdjustmentFlagUseCase {
        return UpdateScoreAdjustmentFlagUseCase(repository)
    }

    @Provides
    fun provideDeleteHeaderLinkUseCase(repository: SettingsRepository): DeleteHeaderLinkUseCase {
        return DeleteHeaderLinkUseCase(repository)
    }

}