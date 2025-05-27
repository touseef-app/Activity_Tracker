package com.example.weatec.features.contacts.di

import android.content.Context
import com.example.weatec.features.contacts.data.ContactsRepositoryImpl
import com.example.weatec.features.contacts.data.api.ContactsService
import com.example.weatec.features.contacts.domain.repository.ContactsRepository
import com.example.weatec.features.contacts.domain.usecase.AddNewContactUseCase
import com.example.weatec.features.contacts.domain.usecase.DeleteContactUseCase
import com.example.weatec.features.contacts.domain.usecase.GetContactDetailsUseCase
import com.example.weatec.features.contacts.domain.usecase.GetContactsUseCase
import com.example.weatec.features.contacts.domain.usecase.UpdateContactDetailsUseCase
import com.example.weatec.features.users.data.UsersRepositoryImpl
import com.example.weatec.features.users.data.api.UsersService
import com.example.weatec.features.users.domain.repository.UsersRepository
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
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
object ContactsModule {


    @Provides
    fun provideContactsService(
        @Named("Retrofit") retrofit: Retrofit
    ): ContactsService {
        return retrofit.create(ContactsService::class.java)
    }


    @Provides
    fun provideContactsRepository(
        @ApplicationContext context: Context,
        service: ContactsService
    ): ContactsRepository {
        return ContactsRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetContactsUseCase(repository: ContactsRepository): GetContactsUseCase {
        return GetContactsUseCase(repository = repository)
    }

    @Provides
    fun provideAddNewUserUseCase(repository: ContactsRepository): AddNewContactUseCase {
        return AddNewContactUseCase(repository = repository)
    }

    @Provides
    fun provideGetContactDetailsUseCase(repository: ContactsRepository): GetContactDetailsUseCase {
        return GetContactDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateContactDetailsUseCase(repository: ContactsRepository): UpdateContactDetailsUseCase {
        return UpdateContactDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideDeleteContactUseCase(repository: ContactsRepository): DeleteContactUseCase {
        return DeleteContactUseCase(repository = repository)
    }

}