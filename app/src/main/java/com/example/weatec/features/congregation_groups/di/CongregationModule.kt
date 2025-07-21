package com.example.weatec.features.congregation_groups.di

import android.content.Context
import com.example.weatec.features.congregation_groups.data.CongregationRepositoryImpl
import com.example.weatec.features.congregation_groups.data.api.CongregationService
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository
import com.example.weatec.features.congregation_groups.domain.use_case.CreateGroupRequestUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetAllCongregationGroupsUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetGroupContactsUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetGroupUsersUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetWmrcGroupUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.UpdateGroupContactsUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.UpdateGroupUsersUseCase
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
}