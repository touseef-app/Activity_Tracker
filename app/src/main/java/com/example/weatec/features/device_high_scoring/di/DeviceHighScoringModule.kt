package com.example.weatec.features.device_high_scoring.di

import android.content.Context
import com.example.weatec.features.device_high_scoring.data.DeviceHighScoringRepositoryImpl
import com.example.weatec.features.device_high_scoring.data.api.DeviceHighScoringService
import com.example.weatec.features.device_high_scoring.domain.repository.DeviceHighScoringRepository
import com.example.weatec.features.device_high_scoring.domain.use_case.GetDevicesHighScoringUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object DeviceHighScoringModule {

    @Provides
    fun provideDeviceHighScoringService(
        @Named("Retrofit") retrofit: Retrofit
    ): DeviceHighScoringService {
        return retrofit.create(DeviceHighScoringService::class.java)
    }

    @Provides
    fun provideDeviceHighScoringRepository(
        @ApplicationContext context: Context,
        service: DeviceHighScoringService
    ): DeviceHighScoringRepository {
        return DeviceHighScoringRepositoryImpl(context, service)
    }

    @Provides
    fun provideGetDevicesHighScoringUseCase(repository: DeviceHighScoringRepository): GetDevicesHighScoringUseCase {
        return GetDevicesHighScoringUseCase(repository)
    }

}
