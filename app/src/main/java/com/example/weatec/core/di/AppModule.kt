package com.example.weatec.core.di

import android.content.Context
import com.example.weatec.core.data.api.ContactService
import com.example.weatec.core.data.api.IncidentService
import com.example.weatec.core.data.api.UserService
import com.example.weatec.core.data.repository.ContactRepositoryImpl
import com.example.weatec.core.data.repository.IncidentsRepositoryImpl
import com.example.weatec.core.data.repository.UserRepositoryImpl
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.core.domain.repository.ContactRepository
import com.example.weatec.core.domain.repository.IncidentsRepository
import com.example.weatec.core.domain.repository.UserRepository
import com.example.weatec.core.domain.use_case.GetIncidentCommentsUseCase
import com.example.weatec.core.domain.use_case.LogoutUseCase
import com.example.weatec.core.domain.use_case.UpdateContactUseCase
import com.example.weatec.features.contacts.domain.repository.ContactsRepository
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


    @Provides
    @Singleton
    fun provideIncidentService(
        @Named("Retrofit") retrofit: Retrofit
    ): IncidentService {
        return retrofit.create(IncidentService::class.java)
    }

    @Provides
    @Singleton
    fun provideIncidentsRepository(
        @ApplicationContext context: Context,
        incidentService: IncidentService
    ): IncidentsRepository {
        return IncidentsRepositoryImpl(
            context = context,
            incidentService = incidentService
        )
    }

    @Provides
    @Singleton
    fun provideGetIncidentCommentsUseCase(incidentsRepository: IncidentsRepository): GetIncidentCommentsUseCase {
        return GetIncidentCommentsUseCase(incidentsRepository = incidentsRepository)
    }

    @Provides
    @Singleton
    fun provideContactService(
        @Named("Retrofit") retrofit: Retrofit
    ): ContactService {
        return retrofit.create(ContactService::class.java)
    }

    @Provides
    @Singleton
    fun provideContactRepository(
        @ApplicationContext context: Context,
        contactService: ContactService
    ): ContactRepository {
        return ContactRepositoryImpl(
            context = context,
            service = contactService
        )
    }

    @Provides
    fun provideUpdateContactUseCase(repository: ContactRepository): UpdateContactUseCase {
        return UpdateContactUseCase(repository = repository)
    }

}