package com.example.weatec.features.system_rules.di

import android.content.Context
import com.example.weatec.features.system_rules.data.RulesRepositoryImpl
import com.example.weatec.features.system_rules.data.api.RulesService
import com.example.weatec.features.system_rules.domain.repository.RulesRepository
import com.example.weatec.features.system_rules.domain.usecase.GetRuleTypesUseCase
import com.example.weatec.features.system_rules.domain.usecase.GetRulesUseCase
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

}