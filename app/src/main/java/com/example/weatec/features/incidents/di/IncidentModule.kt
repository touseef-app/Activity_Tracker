package com.example.weatec.features.incidents.di

import android.content.Context
import com.example.weatec.features.incidents.data.IncidentRepositoryImpl
import com.example.weatec.features.incidents.data.api.IncidentService
import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.incidents.domain.use_case.GetFilteredIncidentsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentCommentsDashboardUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentCommentsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentDetailsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentsStatusUseCase
import com.example.weatec.features.incidents.domain.use_case.GetPresetCommentsUseCase
import com.example.weatec.features.usage_record.presentation.components.EventUsageInfoViewModel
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

}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface IncidentUsageInfoViewModelFactoryEntryPoint {
    fun incidentUsageInfoViewModelFactory(): EventUsageInfoViewModel.Factory
}