package com.weatec.weatecportalv3.features.congregation_groups.di

import android.content.Context
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationRepositoryImpl
import com.weatec.weatecportalv3.features.congregation_groups.data.api.CongregationService
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.CreateGroupRequestUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.DeleteGroupUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetAllCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetDivisionAccessUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupContactsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupDetailsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupRulesUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupUsersUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupUsersWithDeviceCountUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupsWmrcUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetTempDivisionAccessUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetUserGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetWmrcGroupUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.UpdateGroupContactsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.UpdateGroupDetailsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.UpdateGroupUsersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named


@Module
@InstallIn(ViewModelComponent::class)
object CongregationModule {

    @Provides
    fun provideCongregationService(
        @Named("Retrofit") retrofit: Retrofit
    ): CongregationService {
        return retrofit.create(CongregationService::class.java)
    }

    @Provides
    fun provideCongregationRepository(
        @ApplicationContext context: Context,
        service: CongregationService
    ): CongregationRepository {
        return CongregationRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetGroupFilterUseCase(repository: CongregationRepository): GetCongregationGroupsUseCase {
        return GetCongregationGroupsUseCase(repository = repository)
    }

    @Provides
    fun provideGetWmrcGroupUseCase(repository: CongregationRepository): GetWmrcGroupUseCase {
        return GetWmrcGroupUseCase(repository = repository)
    }

    @Provides
    fun provideCreateCongregationGroupRequestUseCase(repository: CongregationRepository): CreateGroupRequestUseCase {
        return CreateGroupRequestUseCase(repository = repository)
    }

    @Provides
    fun provideGetGroupContactsUseCase(repository: CongregationRepository): GetGroupContactsUseCase {
        return GetGroupContactsUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateGroupContactsUseCase(repository: CongregationRepository): UpdateGroupContactsUseCase {
        return UpdateGroupContactsUseCase(repository = repository)
    }

    @Provides
    fun provideGetGroupUsersUseCase(repository: CongregationRepository): GetGroupUsersUseCase {
        return GetGroupUsersUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateGroupUsersUseCase(repository: CongregationRepository): UpdateGroupUsersUseCase {
        return UpdateGroupUsersUseCase(repository = repository)
    }

    @Provides
    fun provideGetAllCongregationGroupsUseCase(repository: CongregationRepository): GetAllCongregationGroupsUseCase {
        return GetAllCongregationGroupsUseCase(repository = repository)
    }

    @Provides
    fun provideGetUserGroupsUseCase(repository: CongregationRepository): GetUserGroupsUseCase {
        return GetUserGroupsUseCase(repository = repository)
    }

    @Provides
    fun provideGetGroupDetailsUseCase(repository: CongregationRepository): GetGroupDetailsUseCase {
        return GetGroupDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideDeleteGroupUseCase(repository: CongregationRepository): DeleteGroupUseCase {
        return DeleteGroupUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateGroupDetailsUseCase(repository: CongregationRepository): UpdateGroupDetailsUseCase {
        return UpdateGroupDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetGroupRulesUseCase(repository: CongregationRepository): GetGroupRulesUseCase {
        return GetGroupRulesUseCase(repository = repository)
    }

    @Provides
    fun provideGetGroupUsersWithDeviceCountUseCase(repository: CongregationRepository): GetGroupUsersWithDeviceCountUseCase {
        return GetGroupUsersWithDeviceCountUseCase(repository = repository)
    }

    @Provides
    fun provideGetDivisionAccessUseCase(repository: CongregationRepository): GetDivisionAccessUseCase {
        return GetDivisionAccessUseCase(repository = repository)
    }

    @Provides
    fun provideGetTempDivisionAccessUseCase(repository: CongregationRepository): GetTempDivisionAccessUseCase {
        return GetTempDivisionAccessUseCase(repository = repository)
    }

    @Provides
    fun provideGetGroupsWmrcUseCase(repository: CongregationRepository): GetGroupsWmrcUseCase {
        return GetGroupsWmrcUseCase(repository = repository)
    }
}