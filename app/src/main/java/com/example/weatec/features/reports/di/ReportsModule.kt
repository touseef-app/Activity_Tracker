package com.example.weatec.features.reports.di

import android.content.Context
import com.example.weatec.features.reports.data.ReportsRepositoryImpl
import com.example.weatec.features.reports.data.api.ReportsService
import com.example.weatec.features.reports.domain.repository.ReportsRepository
import com.example.weatec.features.reports.domain.usecase.GetReportTypesUseCase
import com.example.weatec.features.reports.domain.usecase.GetReportsUseCase
import com.example.weatec.features.reports.domain.usecase.GetScoreAdjReportUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named


@Module
@InstallIn(ViewModelComponent::class)
object ReportsModule {

    @Provides
    fun provideReportsService(
        @Named("Retrofit") retrofit: Retrofit
    ): ReportsService {
        return retrofit.create(ReportsService::class.java)
    }


    @Provides
    fun provideReportsRepository(
        @ApplicationContext context: Context,
        service: ReportsService
    ): ReportsRepository {
        return ReportsRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetReportTypesUseCase(repository: ReportsRepository): GetReportTypesUseCase {
        return GetReportTypesUseCase(repository = repository)
    }

    @Provides
    fun provideGetReportsUseCase(repository: ReportsRepository): GetReportsUseCase {
        return GetReportsUseCase(repository = repository)
    }

    @Provides
    fun provideGetScoreAdjReportUseCase(repository: ReportsRepository): GetScoreAdjReportUseCase {
        return GetScoreAdjReportUseCase(repository = repository)
    }

}