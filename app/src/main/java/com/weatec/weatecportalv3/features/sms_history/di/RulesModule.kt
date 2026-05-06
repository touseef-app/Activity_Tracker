package com.weatec.weatecportalv3.features.sms_history.di

import android.content.Context
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistoryRepositoryImpl
import com.weatec.weatecportalv3.features.sms_history.data.api.SmsHistoryService
import com.weatec.weatecportalv3.features.sms_history.domain.repository.SmsHistoryRepository
import com.weatec.weatecportalv3.features.sms_history.domain.usecase.GetSmsHistoryUseCase
import com.weatec.weatecportalv3.features.system_rules.data.RulesRepositoryImpl
import com.weatec.weatecportalv3.features.system_rules.data.api.RulesService
import com.weatec.weatecportalv3.features.system_rules.domain.repository.RulesRepository
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.CreateRuleCommentUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.CreateRuleUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.DeleteRuleUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.ExportRulesUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetRuleCommentsUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetRuleDetailsUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetRuleTypesUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetRulesUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.UpdateRuleUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named
import kotlin.jvm.java


@Module
@InstallIn(ViewModelComponent::class)
object SmsHistoryModule {

    @Provides
    fun provideSmsHistoryService(
        @Named("Retrofit") retrofit: Retrofit
    ): SmsHistoryService {
        return retrofit.create(SmsHistoryService::class.java)
    }


    @Provides
    fun provideSmsHistoryRepository(
        @ApplicationContext context: Context,
        service: SmsHistoryService
    ): SmsHistoryRepository {
        return SmsHistoryRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetSmsHistoryUseCase(repository: SmsHistoryRepository): GetSmsHistoryUseCase {
        return GetSmsHistoryUseCase(repository = repository)
    }

}