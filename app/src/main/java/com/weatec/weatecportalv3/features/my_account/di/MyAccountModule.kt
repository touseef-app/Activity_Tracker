package com.weatec.weatecportalv3.features.my_account.di

import android.content.Context
import com.weatec.weatecportalv3.features.my_account.data.MyAccountRepositoryImpl
import com.weatec.weatecportalv3.features.my_account.data.api.MyAccountService
import com.weatec.weatecportalv3.features.my_account.domain.repository.MyAccountRepository
import com.weatec.weatecportalv3.features.my_account.domain.use_case.GetBillTypesUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.GetMyContactsUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.GetUserDetailsUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.GetUserDevicesCountUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.UpdateUserDetailsUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.UpdateUserDevicesCountUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named


@Module
@InstallIn(ViewModelComponent::class)
object MyAccountModule {

    @Provides
    fun provideMyAccountService(
        @Named("Retrofit") retrofit: Retrofit
    ): MyAccountService {
        return retrofit.create(MyAccountService::class.java)
    }

    @Provides
    fun provideMyAccountRepository(
        @ApplicationContext context: Context,
        service: MyAccountService
    ): MyAccountRepository {
        return MyAccountRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetUserDetailsUseCase(repository: MyAccountRepository): GetUserDetailsUseCase {
        return GetUserDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetBillTypesUseCase(repository: MyAccountRepository): GetBillTypesUseCase {
        return GetBillTypesUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateUserDetailsUseCase(repository: MyAccountRepository): UpdateUserDetailsUseCase {
        return UpdateUserDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetMyContactsUseCase(repository: MyAccountRepository): GetMyContactsUseCase {
        return GetMyContactsUseCase(repository = repository)
    }

    @Provides
    fun provideGetUserDevicesCountUseCase(repository: MyAccountRepository): GetUserDevicesCountUseCase {
        return GetUserDevicesCountUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateUserDevicesCountUseCase(repository: MyAccountRepository): UpdateUserDevicesCountUseCase {
        return UpdateUserDevicesCountUseCase(repository = repository)
    }

}