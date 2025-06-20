package com.example.weatec.features.dashboard.di

import android.content.Context
import com.example.weatec.features.dashboard.data.DashboardRepositoryImpl
import com.example.weatec.features.dashboard.data.api.DashboardService
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository
import com.example.weatec.features.dashboard.domain.use_case.GetIncidentStatusWiseUseCase
import com.example.weatec.features.dashboard.domain.use_case.GetOpenIncidentsUseCase
import com.example.weatec.features.dashboard.domain.use_case.GetUnreviewedIncidentsReportUseCase
import com.example.weatec.features.dashboard.domain.use_case.GetUsersForUnreviewedFilterUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named

@Module
@InstallIn(ViewModelComponent::class)
object DashboardModule {


    @Provides
    fun provideDashboardService(
        @Named("Retrofit") retrofit: Retrofit
    ): DashboardService {
        return retrofit.create(DashboardService::class.java)
    }


    @Provides
    fun provideDashboardRepository(
        @ApplicationContext context: Context,
        dashboardService: DashboardService
    ): DashboardRepository {
        return DashboardRepositoryImpl(
            context = context,
            dashboardService = dashboardService
        )
    }

    @Provides
    fun provideGetIncidentStatusWiseUseCase(dashboardRepository: DashboardRepository): GetIncidentStatusWiseUseCase {
        return GetIncidentStatusWiseUseCase(dashboardRepository = dashboardRepository)
    }

    @Provides
    fun provideGetUsersForUnreviewedFilterUseCase(dashboardRepository: DashboardRepository): GetUsersForUnreviewedFilterUseCase {
        return GetUsersForUnreviewedFilterUseCase(dashboardRepository = dashboardRepository)
    }

    @Provides
    fun provideGetOpenIncidentsUseCase(dashboardRepository: DashboardRepository): GetOpenIncidentsUseCase {
        return GetOpenIncidentsUseCase(dashboardRepository = dashboardRepository)
    }


    @Provides
    fun provideGetUnreviewedIncidentsReportUseCase(dashboardRepository: DashboardRepository): GetUnreviewedIncidentsReportUseCase {
        return GetUnreviewedIncidentsReportUseCase(dashboardRepository = dashboardRepository)
    }

}