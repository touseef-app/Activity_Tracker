package com.weatec.weatecportalv3.features.installer_source.di

import android.content.Context
import com.weatec.weatecportalv3.features.installer_source.data.InstallerSourceRepositoryImpl
import com.weatec.weatecportalv3.features.installer_source.data.api.InstallerSourceService
import com.weatec.weatecportalv3.features.installer_source.domain.repository.InstallerSourceRepository
import com.weatec.weatecportalv3.features.installer_source.domain.use_case.UpdateInstallerSourceUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object InstallerSourceModule {

    @Provides
    fun provideInstallerSourceService(
        @Named("Retrofit") retrofit: Retrofit
    ): InstallerSourceService {
        return retrofit.create(InstallerSourceService::class.java)
    }

    @Provides
    @Singleton
    fun provideInstallerSourceRepository(
        @ApplicationContext context: Context,
        installerSourceService: InstallerSourceService
    ): InstallerSourceRepository {
        return InstallerSourceRepositoryImpl(context, installerSourceService)
    }

    @Provides
    fun provideUpdateInstallerSourceUseCase(installerSourceRepository: InstallerSourceRepository): UpdateInstallerSourceUseCase {
        return UpdateInstallerSourceUseCase(installerSourceRepository)
    }

}
