package com.weatec.weatecportalv3.features.scoring_dashboard.di

import android.content.Context
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardRepositoryImpl
import com.weatec.weatecportalv3.features.scoring_dashboard.data.api.ScoringDashboardService
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository.ScoringDashboardRepository
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.GetDateWiseStatsUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.GetHorizonStatsUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.GetTimeStatsUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.GetUptimeUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.UpdateSyncTimeUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named


@Module
@InstallIn(ViewModelComponent::class)
object ScoringDashboardModule {

    @Provides
    fun provideScoringDashboardService(
        @Named("Retrofit") retrofit: Retrofit
    ): ScoringDashboardService {
        return retrofit.create(ScoringDashboardService::class.java)
    }

    @Provides
    fun provideScoringDashboardRepository(
        @ApplicationContext context: Context,
        service: ScoringDashboardService
    ): ScoringDashboardRepository {
        return ScoringDashboardRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetTimeStatsUseCase(repository: ScoringDashboardRepository): GetTimeStatsUseCase {
        return GetTimeStatsUseCase(repository = repository)
    }

    @Provides
    fun provideGetUptimeUseCase(repository: ScoringDashboardRepository): GetUptimeUseCase {
        return GetUptimeUseCase(repository = repository)
    }

    @Provides
    fun provideGetDateWiseStatsUseCase(repository: ScoringDashboardRepository): GetDateWiseStatsUseCase {
        return GetDateWiseStatsUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateSyncTimeUseCase(repository: ScoringDashboardRepository): UpdateSyncTimeUseCase {
        return UpdateSyncTimeUseCase(repository = repository)
    }

    @Provides
    fun provideGetHorizonStatsUseCase(repository: ScoringDashboardRepository): GetHorizonStatsUseCase {
        return GetHorizonStatsUseCase(repository = repository)
    }


}