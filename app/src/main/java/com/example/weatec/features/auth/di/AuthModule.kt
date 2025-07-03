package com.example.weatec.features.auth.di

import android.content.Context
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.features.auth.data.AuthRepositoryImpl
import com.example.weatec.features.auth.data.api.AuthService
import com.example.weatec.features.auth.domain.repository.AuthRepository
import com.example.weatec.features.auth.domain.use_case.ForgotPasswordUseCase
import com.example.weatec.features.auth.domain.use_case.GetCurrentUserUseCase
import com.example.weatec.features.auth.domain.use_case.GetPhonesListUseCase
import com.example.weatec.features.auth.domain.use_case.GetUsernamesUseCase
import com.example.weatec.features.auth.domain.use_case.ResetPasswordUseCase
import com.example.weatec.features.auth.domain.use_case.SignInUseCase
import com.example.weatec.features.auth.domain.use_case.VerifyOtpUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named

@Module
@InstallIn(ViewModelComponent::class)
object AuthModule {

    @Provides
    fun provideAuthService(
        @Named("Retrofit") retrofit: Retrofit
    ): AuthService {
        return retrofit.create(AuthService::class.java)
    }

    @Provides
    fun provideAuthRepository(
        @ApplicationContext context: Context,
        preferencesRepository: PreferencesRepository,
        authService: AuthService
    ): AuthRepository {
        return AuthRepositoryImpl(context = context,preferencesRepository = preferencesRepository, authService = authService)
    }

    @Provides
    fun provideSignInUseCase(authRepository: AuthRepository): SignInUseCase {
        return SignInUseCase(authRepository)
    }

    @Provides
    fun provideForgotPasswordUseCase(authRepository: AuthRepository): ForgotPasswordUseCase {
        return ForgotPasswordUseCase(authRepository)
    }

    @Provides
    fun provideGetUsernamesUseCase(authRepository: AuthRepository): GetUsernamesUseCase {
        return GetUsernamesUseCase(authRepository)
    }

    @Provides
    fun provideGetPhonesListUseCase(authRepository: AuthRepository): GetPhonesListUseCase {
        return GetPhonesListUseCase(authRepository)
    }

    @Provides
    fun provideVerifyOtpUseCase(authRepository: AuthRepository): VerifyOtpUseCase {
        return VerifyOtpUseCase(authRepository)
    }

    @Provides
    fun provideResetPasswordUseCase(authRepository: AuthRepository): ResetPasswordUseCase {
        return ResetPasswordUseCase(authRepository)
    }

    @Provides
    fun provideGetCurrentUserUseCase(authRepository: AuthRepository): GetCurrentUserUseCase {
        return GetCurrentUserUseCase(authRepository)
    }

}