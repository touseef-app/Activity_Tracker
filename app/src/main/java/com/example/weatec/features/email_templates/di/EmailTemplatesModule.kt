package com.example.weatec.features.email_templates.di

import android.content.Context
import com.example.weatec.features.device_high_scoring.data.DeviceHighScoringRepositoryImpl
import com.example.weatec.features.device_high_scoring.data.api.DeviceHighScoringService
import com.example.weatec.features.device_high_scoring.domain.repository.DeviceHighScoringRepository
import com.example.weatec.features.device_high_scoring.domain.use_case.GetDevicesHighScoringUseCase
import com.example.weatec.features.email_templates.data.EmailTemplatesRepositoryImpl
import com.example.weatec.features.email_templates.data.api.EmailTemplatesService
import com.example.weatec.features.email_templates.domain.repository.EmailTemplatesRepository
import com.example.weatec.features.email_templates.domain.use_case.DeleteEmailTemplateUseCase
import com.example.weatec.features.email_templates.domain.use_case.GetEmailHistoryUseCase
import com.example.weatec.features.email_templates.domain.use_case.GetEmailTemplatesUseCase
import com.example.weatec.features.email_templates.domain.use_case.UpdateEmailTemplateUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object EmailTemplatesModule {

    @Provides
    fun provideEmailTemplatesService(
        @Named("Retrofit") retrofit: Retrofit
    ): EmailTemplatesService {
        return retrofit.create(EmailTemplatesService::class.java)
    }

    @Provides
    fun provideEmailTemplatesRepository(
        @ApplicationContext context: Context,
        service: EmailTemplatesService
    ): EmailTemplatesRepository {
        return EmailTemplatesRepositoryImpl(context, service)
    }

    @Provides
    fun provideGetEmailTemplatesUseCase(repository: EmailTemplatesRepository): GetEmailTemplatesUseCase {
        return GetEmailTemplatesUseCase(repository)
    }

    @Provides
    fun provideDeleteEmailTemplateUseCase(repository: EmailTemplatesRepository): DeleteEmailTemplateUseCase {
        return DeleteEmailTemplateUseCase(repository)
    }

    @Provides
    fun provideUpdateEmailTemplateUseCase(repository: EmailTemplatesRepository): UpdateEmailTemplateUseCase {
        return UpdateEmailTemplateUseCase(repository)
    }

    @Provides
    fun provideGetEmailHistoryUseCase(repository: EmailTemplatesRepository): GetEmailHistoryUseCase {
        return GetEmailHistoryUseCase(repository)
    }

}
