package com.weatec.weatecportalv3.features.devices.di

import android.content.Context
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.weatec.weatecportalv3.features.devices.data.DeviceRepositoryImpl
import com.weatec.weatecportalv3.features.devices.data.api.DeviceService
import com.weatec.weatecportalv3.features.devices.domain.use_case.AddDeviceToUserUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.DeleteDeviceUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetAllDevicesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceDetailsUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDevicePlatformsUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceTypesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetFilteredDevicesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetUserDevicesUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.UnAssignDeviceUseCase
import com.weatec.weatecportalv3.features.devices.domain.use_case.UpdateDeviceUseCase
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
    fun provideGetDevicesUseCase(deviceRepository: DeviceRepository): GetFilteredDevicesUseCase {
        return GetFilteredDevicesUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideGetDeviceSourcesUseCase(deviceRepository: DeviceRepository): GetDeviceSourcesUseCase {
        return GetDeviceSourcesUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideGetDevicePlatformsUseCase(deviceRepository: DeviceRepository): GetDevicePlatformsUseCase {
        return GetDevicePlatformsUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideGetDeviceDetailsUseCase(deviceRepository: DeviceRepository): GetDeviceDetailsUseCase {
        return GetDeviceDetailsUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideGetDeviceTypesUseCase(deviceRepository: DeviceRepository): GetDeviceTypesUseCase {
        return GetDeviceTypesUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideGetUserDevicesUseCase(deviceRepository: DeviceRepository): GetUserDevicesUseCase {
        return GetUserDevicesUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideGetAllDevicesUseCase(deviceRepository: DeviceRepository): GetAllDevicesUseCase {
        return GetAllDevicesUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideUpdateDeviceUseCase(deviceRepository: DeviceRepository): UpdateDeviceUseCase {
        return UpdateDeviceUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideUnAssignDeviceUseCase(deviceRepository: DeviceRepository): UnAssignDeviceUseCase {
        return UnAssignDeviceUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideDeleteDeviceUseCase(deviceRepository: DeviceRepository): DeleteDeviceUseCase {
        return DeleteDeviceUseCase(deviceRepository)
    }

    @Provides
    @Singleton
    fun provideAddDeviceToUserUseCase(deviceRepository: DeviceRepository): AddDeviceToUserUseCase {
        return AddDeviceToUserUseCase(deviceRepository)
    }

}
