package com.weatec.weatecportalv3.features.users.di

import android.content.Context
import com.weatec.weatecportalv3.features.users.data.UsersRepositoryImpl
import com.weatec.weatecportalv3.features.users.data.api.UsersService
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository
import com.weatec.weatecportalv3.features.users.domain.use_case.AddUserUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.CheckUsernameAvailabilityUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.DeleteChurchDirectoryLoginUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.DeleteUserUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.EmailNewPasswordUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetAllStatesUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetChurchDirectoryLoginsUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetLoginHistoryUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetRolesUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetTempDivisionUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUserContactsUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUserDetailUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUserRulesUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUsersListUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUsersUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetWmrcCongregationsUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.RelocateUserUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.RemoveUserContactUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.UpdateUserContactUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.UpdateUserUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named

@Module
@InstallIn(ViewModelComponent::class)
object UsersModule {

    @Provides
    fun provideUsersService(
        @Named("Retrofit") retrofit: Retrofit
    ): UsersService {
        return retrofit.create(UsersService::class.java)
    }

    @Provides
    fun provideUsersRepository(
        @ApplicationContext context: Context,
        usersService: UsersService
    ): UsersRepository {
        return UsersRepositoryImpl(
            context = context,
            usersService = usersService
        )
    }

    @Provides
    fun provideGetUsersUseCase(usersRepository: UsersRepository): GetUsersUseCase {
        return GetUsersUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetRolesUseCase(usersRepository: UsersRepository): GetRolesUseCase {
        return GetRolesUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetAllStatesUseCase(usersRepository: UsersRepository): GetAllStatesUseCase {
        return GetAllStatesUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideAddUserUseCase(usersRepository: UsersRepository): AddUserUseCase {
        return AddUserUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetChurchDirectoryLoginsUseCase(usersRepository: UsersRepository): GetChurchDirectoryLoginsUseCase {
        return GetChurchDirectoryLoginsUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetUserRulesUseCase(usersRepository: UsersRepository): GetUserRulesUseCase {
        return GetUserRulesUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideDeleteChurchDirectoryLoginUseCase(usersRepository: UsersRepository): DeleteChurchDirectoryLoginUseCase {
        return DeleteChurchDirectoryLoginUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetUserContactsUseCase(usersRepository: UsersRepository): GetUserContactsUseCase {
        return GetUserContactsUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideUpdateUserContactUseCase(usersRepository: UsersRepository): UpdateUserContactUseCase {
        return UpdateUserContactUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideRemoveUserContactUseCase(usersRepository: UsersRepository): RemoveUserContactUseCase {
        return RemoveUserContactUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetLoginHistoryUseCase(usersRepository: UsersRepository): GetLoginHistoryUseCase {
        return GetLoginHistoryUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetTempDivisionUseCase(usersRepository: UsersRepository): GetTempDivisionUseCase {
        return GetTempDivisionUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetUserDetailUseCase(usersRepository: UsersRepository): GetWmrcCongregationsUseCase {
        return GetWmrcCongregationsUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetWmrcCongregationsUseCase(usersRepository: UsersRepository): GetUserDetailUseCase {
        return GetUserDetailUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideUpdateUserUseCase(usersRepository: UsersRepository): UpdateUserUseCase {
        return UpdateUserUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideDeleteUserUseCase(usersRepository: UsersRepository): DeleteUserUseCase {
        return DeleteUserUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideRelocateUserUseCase(usersRepository: UsersRepository): RelocateUserUseCase {
        return RelocateUserUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetUsersListUseCase(usersRepository: UsersRepository): GetUsersListUseCase {
        return GetUsersListUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideEmailNewPasswordUseCase(usersRepository: UsersRepository): EmailNewPasswordUseCase {
        return EmailNewPasswordUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideCheckUsernameAvailabilityUseCase(usersRepository: UsersRepository): CheckUsernameAvailabilityUseCase {
        return CheckUsernameAvailabilityUseCase(usersRepository = usersRepository)
    }

}