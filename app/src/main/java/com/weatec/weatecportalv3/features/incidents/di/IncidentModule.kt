package com.weatec.weatecportalv3.features.incidents.di

import android.content.Context
import com.weatec.weatecportalv3.features.incidents.data.IncidentRepositoryImpl
import com.weatec.weatecportalv3.features.incidents.data.api.IncidentService
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository
import com.weatec.weatecportalv3.features.incidents.domain.use_case.AddIncidentCommentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.ClearIncidentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.CloseMultipleIncidentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.CombineIncidentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.CreatePresetCommentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.DeletePresetCommentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetFilteredIncidentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetGuidelineCategoriesUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentAppUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentCommentsDashboardUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentCommentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentDetailsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentLogsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentLogsWOPaginationUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentUserContactsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsFilteredWithEventsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsStatusUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsToCombineUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetPresetCommentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetUnreviewedFlagsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetUserIncidentCommentsDashboardUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.RequestRuleAndScoreAdjustmentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.SkipIncidentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdateIncidentScoreUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdateIncidentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdatePresetCommentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdatePresetCommentsOrderUseCase
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventUsageInfoViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object IncidentModule {

    @Provides
    fun provideIncidentService(
        @Named("Retrofit") retrofit: Retrofit
    ): IncidentService {
        return retrofit.create(IncidentService::class.java)
    }

    @Provides
    @Singleton
    fun provideIncidentRepository(
        @ApplicationContext context: Context,
        service: IncidentService
    ): IncidentRepository {
        return IncidentRepositoryImpl(context, service)
    }

    @Provides
    @Singleton
    fun provideGetFilteredIncidentsUseCase(repository: IncidentRepository): GetFilteredIncidentsUseCase {
        return GetFilteredIncidentsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentsStatusUseCase(repository: IncidentRepository): GetIncidentsStatusUseCase {
        return GetIncidentsStatusUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentDetailsUseCase(repository: IncidentRepository): GetIncidentDetailsUseCase {
        return GetIncidentDetailsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentCommentsUseCase(repository: IncidentRepository): GetIncidentCommentsUseCase {
        return GetIncidentCommentsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetPresetCommentsUseCase(repository: IncidentRepository): GetPresetCommentsUseCase {
        return GetPresetCommentsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentCommentsDashboardUseCase(repository: IncidentRepository): GetIncidentCommentsDashboardUseCase {
        return GetIncidentCommentsDashboardUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetUserIncidentCommentsDashboardUseCase(repository: IncidentRepository): GetUserIncidentCommentsDashboardUseCase {
        return GetUserIncidentCommentsDashboardUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUpdatePresetCommentUseCase(repository: IncidentRepository): UpdatePresetCommentUseCase {
        return UpdatePresetCommentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideDeletePresetCommentUseCase(repository: IncidentRepository): DeletePresetCommentUseCase {
        return DeletePresetCommentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCreatePresetCommentUseCase(repository: IncidentRepository): CreatePresetCommentUseCase {
        return CreatePresetCommentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUpdatePresetCommentsOrderUseCase(repository: IncidentRepository): UpdatePresetCommentsOrderUseCase {
        return UpdatePresetCommentsOrderUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUpdateIncidentUseCase(repository: IncidentRepository): UpdateIncidentUseCase {
        return UpdateIncidentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUpdateIncidentScoreUseCase(repository: IncidentRepository): UpdateIncidentScoreUseCase {
        return UpdateIncidentScoreUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetUnreviewedFlagsUseCase(repository: IncidentRepository): GetUnreviewedFlagsUseCase {
        return GetUnreviewedFlagsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSkipIncidentUseCase(repository: IncidentRepository): SkipIncidentUseCase {
        return SkipIncidentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideRequestRuleAndScoreAdjustmentUseCase(repository: IncidentRepository): RequestRuleAndScoreAdjustmentUseCase {
        return RequestRuleAndScoreAdjustmentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetGuidelineCategoriesUseCase(repository: IncidentRepository): GetGuidelineCategoriesUseCase {
        return GetGuidelineCategoriesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideClearIncidentUseCase(repository: IncidentRepository): ClearIncidentUseCase {
        return ClearIncidentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCloseMultipleIncidentsUseCase(repository: IncidentRepository): CloseMultipleIncidentsUseCase {
        return CloseMultipleIncidentsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentUserContactsUseCase(repository: IncidentRepository): GetIncidentUserContactsUseCase {
        return GetIncidentUserContactsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentsToCombineUseCase(repository: IncidentRepository): GetIncidentsToCombineUseCase {
        return GetIncidentsToCombineUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCombineIncidentsUseCase(repository: IncidentRepository): CombineIncidentsUseCase {
        return CombineIncidentsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentAppUseCase(repository: IncidentRepository): GetIncidentAppUseCase {
        return GetIncidentAppUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentLogsUseCase(repository: IncidentRepository): GetIncidentLogsUseCase {
        return GetIncidentLogsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentLogsWOPaginationUseCase(repository: IncidentRepository): GetIncidentLogsWOPaginationUseCase {
        return GetIncidentLogsWOPaginationUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideAddIncidentCommentUseCase(repository: IncidentRepository): AddIncidentCommentUseCase {
        return AddIncidentCommentUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetIncidentsFilteredWithEventsUseCase(repository: IncidentRepository): GetIncidentsFilteredWithEventsUseCase {
        return GetIncidentsFilteredWithEventsUseCase(repository)
    }

}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface IncidentUsageInfoViewModelFactoryEntryPoint {
    fun incidentUsageInfoViewModelFactory(): EventUsageInfoViewModel.Factory
}