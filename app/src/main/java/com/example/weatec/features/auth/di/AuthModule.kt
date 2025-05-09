package com.example.weatec.features.auth.di

import android.content.Context
import com.example.weatec.features.auth.data.AuthRepositoryImpl
import com.example.weatec.features.auth.data.api.AuthService
import com.example.weatec.features.auth.domain.repository.AuthRepository
import com.example.weatec.features.auth.domain.use_case.SignInUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    fun provideAuthService(
        @Named("Retrofit") retrofit: Retrofit
    ): AuthService {
        return retrofit.create(AuthService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        @ApplicationContext context: Context,
        authService: AuthService
    ): AuthRepository {
        return AuthRepositoryImpl(context = context, authService = authService)
    }

    @Provides
    @Singleton
    fun provideSignInUseCase(authRepository: AuthRepository): SignInUseCase {
        return SignInUseCase(authRepository)
    }

}