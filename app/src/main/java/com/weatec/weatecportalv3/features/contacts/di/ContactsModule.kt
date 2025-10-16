package com.weatec.weatecportalv3.features.contacts.di

import android.content.Context
import com.weatec.weatecportalv3.features.contacts.data.ContactsRepositoryImpl
import com.weatec.weatecportalv3.features.contacts.data.api.ContactsService
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository
import com.weatec.weatecportalv3.features.contacts.domain.usecase.AddNewContactUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.DeleteContactUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.GetContactDetailsUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.GetContactLinkedUsersUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.GetContactsUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.GetAllContactsUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.UpdateContactDetailsUseCase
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

    @Provides
    fun provideGetContactLinkedUsersUseCase(repository: ContactsRepository): GetContactLinkedUsersUseCase {
        return GetContactLinkedUsersUseCase(repository = repository)
    }

    @Provides
    fun provideGetAllContactsUseCase(repository: ContactsRepository): GetAllContactsUseCase {
        return GetAllContactsUseCase(repository = repository)
    }

}