package com.weatec.weatecportalv3.core.di

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.UserService
import com.weatec.weatecportalv3.core.data.repository.UserRepositoryImpl
import com.weatec.weatecportalv3.core.domain.PreferencesRepository
import com.weatec.weatecportalv3.core.domain.repository.UserRepository
import com.weatec.weatecportalv3.core.domain.use_case.LogoutUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {


    @Provides
    @Singleton
    fun provideUserService(
        @Named("Retrofit") retrofit: Retrofit
    ): UserService {
        return retrofit.create(UserService::class.java)
    }


    @Provides
    @Singleton
    fun provideUserRepository(
        @ApplicationContext context: Context,
        preferencesRepository: PreferencesRepository,
        userService: UserService
    ): UserRepository {
        return UserRepositoryImpl(
            context = context,
            preferencesRepository = preferencesRepository,
            userService = userService
        )
    }

    @Provides
    @Singleton
    fun provideLogoutUseCase(userRepository: UserRepository): LogoutUseCase {
        return LogoutUseCase(userRepository = userRepository)
    }


}