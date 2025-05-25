package com.example.weatec.features.users.di

import android.content.Context
import com.example.weatec.features.users.data.UsersRepositoryImpl
import com.example.weatec.features.users.data.api.UsersService
import com.example.weatec.features.users.domain.repository.UsersRepository
import com.example.weatec.features.users.domain.use_case.AddNewContactUseCase
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import com.example.weatec.features.users.domain.use_case.GetContactsUseCase
import com.example.weatec.features.users.domain.use_case.GetGroupFilterUseCase
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import com.example.weatec.features.users.domain.use_case.GetUsersUseCase
import com.example.weatec.features.users.domain.use_case.GetWmrcGroupUseCase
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
    fun provideGetGroupFilterUseCase(usersRepository: UsersRepository): GetGroupFilterUseCase {
        return GetGroupFilterUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetWmrcGroupUseCase(usersRepository: UsersRepository): GetWmrcGroupUseCase {
        return GetWmrcGroupUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideGetContactsUseCase(usersRepository: UsersRepository): GetContactsUseCase {
        return GetContactsUseCase(usersRepository = usersRepository)
    }

    @Provides
    fun provideAddNewUserUseCase(usersRepository: UsersRepository): AddNewContactUseCase {
        return AddNewContactUseCase(usersRepository = usersRepository)
    }

}