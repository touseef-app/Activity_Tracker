package com.example.weatec.features.apps.di

import android.content.Context
import com.example.weatec.features.apps.data.AppsRepositoryImpl
import com.example.weatec.features.apps.data.api.AppsService
import com.example.weatec.features.apps.domain.usecase.CreateAppGroupUseCase
import com.example.weatec.features.apps.domain.usecase.GetAllAppGroupsUseCase
import com.example.weatec.features.apps.domain.usecase.GetInstallerSourcesUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppDetailsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppGroupsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppGuidelineCategoriesUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppInstallerSourcesUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppsUseCase
import com.example.weatec.features.apps.domain.repository.AppsRepository
import com.example.weatec.features.apps.domain.usecase.AssignAppToUserUseCase
import com.example.weatec.features.apps.domain.usecase.CategorizeNewAppUseCase
import com.example.weatec.features.apps.domain.usecase.CreateAppCategoryUseCase
import com.example.weatec.features.apps.domain.usecase.DeleteAppGuidelineCategoryUseCase
import com.example.weatec.features.apps.domain.usecase.DeleteAppUseCase
import com.example.weatec.features.apps.domain.usecase.GetAllAppGuidelineCategoriesUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppGroupDetailUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppTypesUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppUsageLengthUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppsInGroupUseCase
import com.example.weatec.features.settings.domain.usecase.GetCategoryLevelsUseCase
import com.example.weatec.features.apps.domain.usecase.GetCategoryTypesUseCase
import com.example.weatec.features.apps.domain.usecase.GetSameCategoryAppsUseCase
import com.example.weatec.features.apps.domain.usecase.GetUniqueNewAppUseCase
import com.example.weatec.features.apps.domain.usecase.GetUserAssignedAppDetailsUseCase
import com.example.weatec.features.apps.domain.usecase.GetUserAssignedAppsUseCase
import com.example.weatec.features.apps.domain.usecase.SkipNewAppUseCase
import com.example.weatec.features.apps.domain.usecase.UnGroupAppUseCase
import com.example.weatec.features.apps.domain.usecase.UpdateAppDetailsUseCase
import com.example.weatec.features.apps.domain.usecase.UpdateAppGroupUseCase
import com.example.weatec.features.apps.domain.usecase.UpdateAppGuidelineCategoryUseCase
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
    fun provideAssignAppToUserUseCase(repository: AppsRepository): AssignAppToUserUseCase {
        return AssignAppToUserUseCase(repository = repository)
    }

    @Provides
    fun provideGetUserAssignedAppDetailsUseCase(repository: AppsRepository): GetUserAssignedAppDetailsUseCase {
        return GetUserAssignedAppDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetUserAssignedAppsUseCase(repository: AppsRepository): GetUserAssignedAppsUseCase {
        return GetUserAssignedAppsUseCase(repository = repository)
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
    fun provideGetAllAppGroupsUseCase(repository: AppsRepository): GetAllAppGroupsUseCase {
        return GetAllAppGroupsUseCase(repository = repository)
    }

    @Provides
    fun provideGetAllInstallerSourcesUseCase(repository: AppsRepository): GetInstallerSourcesUseCase {
        return GetInstallerSourcesUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppInstallerSourcesUseCase(repository: AppsRepository): GetAppInstallerSourcesUseCase {
        return GetAppInstallerSourcesUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppGuidelineCategoriesUseCase(repository: AppsRepository): GetAppGuidelineCategoriesUseCase {
        return GetAppGuidelineCategoriesUseCase(repository = repository)
    }

    @Provides
    fun provideGetAllAppGuidelineCategoriesUseCase(repository: AppsRepository): GetAllAppGuidelineCategoriesUseCase {
        return GetAllAppGuidelineCategoriesUseCase(repository = repository)
    }

    @Provides
    fun provideGetCategoryTypesUseCase(repository: AppsRepository): GetCategoryTypesUseCase {
        return GetCategoryTypesUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppDetailsUseCase(repository: AppsRepository): GetAppDetailsUseCase {
        return GetAppDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideCreateAppGroupUseCase(repository: AppsRepository): CreateAppGroupUseCase {
        return CreateAppGroupUseCase(repository = repository)
    }

    @Provides
    fun provideCreateAppCategoryUseCase(repository: AppsRepository): CreateAppCategoryUseCase {
        return CreateAppCategoryUseCase(repository = repository)
    }

    @Provides
    fun provideGetSameCategoryAppsUseCase(repository: AppsRepository): GetSameCategoryAppsUseCase {
        return GetSameCategoryAppsUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateAppDetailsUseCase(repository: AppsRepository): UpdateAppDetailsUseCase {
        return UpdateAppDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppTypesUseCase(repository: AppsRepository): GetAppTypesUseCase {
        return GetAppTypesUseCase(repository = repository)
    }

    @Provides
    fun provideDeleteAppUseCase(repository: AppsRepository): DeleteAppUseCase {
        return DeleteAppUseCase(repository = repository)
    }

    @Provides
    fun provideUnGroupAppUseCase(repository: AppsRepository): UnGroupAppUseCase {
        return UnGroupAppUseCase(repository = repository)
    }

    @Provides
    fun provideGetUniqueNewAppUseCase(repository: AppsRepository): GetUniqueNewAppUseCase {
        return GetUniqueNewAppUseCase(repository = repository)
    }

    @Provides
    fun provideSkipNewAppUseCase(repository: AppsRepository): SkipNewAppUseCase {
        return SkipNewAppUseCase(repository = repository)
    }

    @Provides
    fun provideCategorizeNewAppUseCase(repository: AppsRepository): CategorizeNewAppUseCase {
        return CategorizeNewAppUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppsInGroupUseCase(repository: AppsRepository): GetAppsInGroupUseCase {
        return GetAppsInGroupUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppGroupDetailUseCase(repository: AppsRepository): GetAppGroupDetailUseCase {
        return GetAppGroupDetailUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateAppGroupUseCase(repository: AppsRepository): UpdateAppGroupUseCase {
        return UpdateAppGroupUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateAppGuidelineCategoryUseCase(repository: AppsRepository): UpdateAppGuidelineCategoryUseCase {
        return UpdateAppGuidelineCategoryUseCase(repository = repository)
    }

    @Provides
    fun provideDeleteAppGuidelineCategoryUseCase(repository: AppsRepository): DeleteAppGuidelineCategoryUseCase {
        return DeleteAppGuidelineCategoryUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppUsageLengthUseCase(repository: AppsRepository): GetAppUsageLengthUseCase {
        return GetAppUsageLengthUseCase(repository = repository)
    }

}