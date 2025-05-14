package com.example.weatec.features.auth.di

import android.content.Context
import com.example.weatec.features.auth.data.AuthRepositoryImpl
import com.example.weatec.features.auth.data.api.AuthService
import com.example.weatec.features.auth.domain.repository.AuthRepository
import com.example.weatec.features.auth.domain.use_case.SignInUseCase
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.DeviceRepositoryImpl
import com.example.weatec.features.devices.data.api.DeviceService
import com.example.weatec.features.devices.domain.use_case.GetDevicesUseCase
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
object DeviceModule {

    @Provides
    fun provideDeviceService(
        @Named("Retrofit") retrofit: Retrofit
    ): DeviceService {
        return retrofit.create(DeviceService::class.java)
    }

    @Provides
    @Singleton
    fun provideDeviceRepository(
        @ApplicationContext context: Context,
        deviceService: DeviceService
    ): DeviceRepository {
        return DeviceRepositoryImpl(context, deviceService)
    }

    @Provides
    @Singleton
    fun provideGetDevicesUseCase(deviceRepository: DeviceRepository): GetDevicesUseCase {
        return GetDevicesUseCase(deviceRepository)
    }

}