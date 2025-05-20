package com.example.weatec.features.usage_record.di

import android.content.Context
import com.example.weatec.features.usage_record.data.UsageRecordRepositoryImpl
import com.example.weatec.features.usage_record.data.api.UsageRecordService
import com.example.weatec.features.usage_record.domain.repository.UsageRecordRepository
import com.example.weatec.features.usage_record.domain.use_case.GetFilterUsersUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetRecordsUseCase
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
object UsageRecordModule {

    @Provides
    fun provideUsageRecordService(
        @Named("Retrofit") retrofit: Retrofit
    ): UsageRecordService {
        return retrofit.create(UsageRecordService::class.java)
    }

    @Provides
    @Singleton
    fun provideUsageRecordRepository(
        @ApplicationContext context: Context,
        service: UsageRecordService
    ): UsageRecordRepository {
        return UsageRecordRepositoryImpl(context, service)
    }

    @Provides
    @Singleton
    fun provideGetRecordsUseCase(repository: UsageRecordRepository): GetRecordsUseCase {
        return GetRecordsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetFilterUsersUseCase(repository: UsageRecordRepository): GetFilterUsersUseCase {
        return GetFilterUsersUseCase(repository)
    }
}