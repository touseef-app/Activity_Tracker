package com.example.weatec.core.di

import android.content.Context
import com.example.weatec.core.data.api.UserService
import com.example.weatec.core.data.repository.UserRepositoryImpl
import com.example.weatec.core.domain.repository.UserRepository
import com.example.weatec.core.domain.use_case.LogoutUseCase
import com.example.weatec.features.auth.data.AuthRepositoryImpl
import com.example.weatec.features.auth.data.api.AuthService
import com.example.weatec.features.auth.domain.repository.AuthRepository
import com.example.weatec.features.auth.domain.use_case.SignInUseCase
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
    fun provideUserService(
        @Named("Retrofit") retrofit: Retrofit
    ): UserService {
        return retrofit.create(UserService::class.java)
    }


    @Provides
    @Singleton
    fun provideUserRepository(
        @ApplicationContext context: Context,
        userService: UserService
    ): UserRepository {
        return UserRepositoryImpl(
            context = context,
            userService = userService
        )
    }

    @Provides
    @Singleton
    fun provideLogoutUseCase(userRepository: UserRepository): LogoutUseCase {
        return LogoutUseCase(userRepository = userRepository)
    }

}