package com.weatec.weatecportalv3.features.system_rules.di

import android.content.Context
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
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetSiteRulesUseCase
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
object RulesModule {

    @Provides
    fun provideRulesService(
        @Named("Retrofit") retrofit: Retrofit
    ): RulesService {
        return retrofit.create(RulesService::class.java)
    }


    @Provides
    fun provideRulesRepository(
        @ApplicationContext context: Context,
        service: RulesService
    ): RulesRepository {
        return RulesRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetRuleTypesUseCase(repository: RulesRepository): GetRuleTypesUseCase {
        return GetRuleTypesUseCase(repository = repository)
    }

    @Provides
    fun provideGetRulesUseCase(repository: RulesRepository): GetRulesUseCase {
        return GetRulesUseCase(repository = repository)
    }

    @Provides
    fun provideGetRuleDetailsUseCase(repository: RulesRepository): GetRuleDetailsUseCase {
        return GetRuleDetailsUseCase(repository = repository)
    }

    @Provides
    fun provideGetRuleCommentsUseCase(repository: RulesRepository): GetRuleCommentsUseCase {
        return GetRuleCommentsUseCase(repository = repository)
    }

    @Provides
    fun provideCreateRuleCommentUseCase(repository: RulesRepository): CreateRuleCommentUseCase {
        return CreateRuleCommentUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateRuleUseCase(repository: RulesRepository): UpdateRuleUseCase {
        return UpdateRuleUseCase(repository = repository)
    }

    @Provides
    fun provideCreateRuleUseCase(repository: RulesRepository): CreateRuleUseCase {
        return CreateRuleUseCase(repository = repository)
    }

    @Provides
    fun provideDeleteRuleUseCase(repository: RulesRepository): DeleteRuleUseCase {
        return DeleteRuleUseCase(repository = repository)
    }

    @Provides
    fun provideExportRulesUseCase(repository: RulesRepository): ExportRulesUseCase {
        return ExportRulesUseCase(repository = repository)
    }

    @Provides
    fun provideGetSiteRulesUseCase(repository: RulesRepository): GetSiteRulesUseCase {
        return GetSiteRulesUseCase(repository = repository)
    }

}