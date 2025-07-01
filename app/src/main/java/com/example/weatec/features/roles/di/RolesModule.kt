package com.example.weatec.features.roles.di

import android.content.Context
import com.example.weatec.features.apps.domain.repository.AppsRepository
import com.example.weatec.features.roles.data.RolesRepositoryImpl
import com.example.weatec.features.roles.data.api.RolesService
import com.example.weatec.features.roles.domain.repository.RolesRepository
import com.example.weatec.features.roles.domain.usecase.GetPermissionGroupsForRoleUseCase
import com.example.weatec.features.roles.domain.usecase.GetPermissionGroupsUseCase
import com.example.weatec.features.roles.domain.usecase.GetRolesListUseCase
import com.example.weatec.features.roles.domain.usecase.UpdatePermissionsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named


@Module
@InstallIn(ViewModelComponent::class)
object RolesModule {


    @Provides
    fun provideRolesService(
        @Named("Retrofit") retrofit: Retrofit
    ): RolesService {
        return retrofit.create(RolesService::class.java)
    }


    @Provides
    fun provideAppsRepository(
        @ApplicationContext context: Context,
        service: RolesService
    ): RolesRepository {
        return RolesRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetRolesListUseCase(repository: RolesRepository): GetRolesListUseCase {
        return GetRolesListUseCase(repository = repository)
    }

    @Provides
    fun provideGetPermissionGroupsForRoleUseCase(repository: RolesRepository): GetPermissionGroupsForRoleUseCase {
        return GetPermissionGroupsForRoleUseCase(repository = repository)
    }

    @Provides
    fun provideGetPermissionGroupsUseCase(repository: RolesRepository): GetPermissionGroupsUseCase {
        return GetPermissionGroupsUseCase(repository = repository)
    }

    @Provides
    fun provideUpdatePermissionsUseCase(repository: RolesRepository): UpdatePermissionsUseCase {
        return UpdatePermissionsUseCase(repository = repository)
    }

}