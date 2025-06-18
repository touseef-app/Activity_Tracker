package com.example.weatec.features.apps.di

import android.content.Context
import com.example.weatec.features.apps.data.AppsRepositoryImpl
import com.example.weatec.features.apps.data.api.AppsService
import com.example.weatec.features.apps.domain.usecase.CreateAppGroupUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppDetailsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppGroupsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppsUseCase
import com.example.weatec.features.contacts.domain.repository.AppsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named


@Module
@InstallIn(ViewModelComponent::class)
object AppsModule {


    @Provides
    fun provideAppsService(
        @Named("Retrofit") retrofit: Retrofit
    ): AppsService {
        return retrofit.create(AppsService::class.java)
    }


    @Provides
    fun provideAppsRepository(
        @ApplicationContext context: Context,
        service: AppsService
    ): AppsRepository {
        return AppsRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetAppsUseCase(repository: AppsRepository): GetAppsUseCase {
        return GetAppsUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppGroupsUseCase(repository: AppsRepository): GetAppGroupsUseCase {
        return GetAppGroupsUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppDetailsUseCase(repository: AppsRepository): GetAppDetailsUseCase {
        return GetAppDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideCreateAppGroupUseCase(repository: AppsRepository): CreateAppGroupUseCase {
        return CreateAppGroupUseCase(repository = repository)
    }

}