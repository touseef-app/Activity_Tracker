package com.weatec.weatecportalv3.features.usage_record.di

import android.content.Context
import com.weatec.weatecportalv3.features.usage_record.data.EventsRepositoryImpl
import com.weatec.weatecportalv3.features.usage_record.data.api.EventsService
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetAppEventsUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventCategoriesUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventDetailsUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventLogsUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventRulesUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventsCountUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetFilterUsersUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetFilteredEventsUseCase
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
object EventsModule {

    @Provides
    fun provideUsageRecordService(
        @Named("Retrofit") retrofit: Retrofit
    ): EventsService {
        return retrofit.create(EventsService::class.java)
    }

    @Provides
    @Singleton
    fun provideUsageRecordRepository(
        @ApplicationContext context: Context,
        service: EventsService
    ): EventsRepository {
        return EventsRepositoryImpl(context, service)
    }

    @Provides
    @Singleton
    fun provideGetFilteredEventsUseCase(repository: EventsRepository): GetFilteredEventsUseCase {
        return GetFilteredEventsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetFilterUsersUseCase(repository: EventsRepository): GetFilterUsersUseCase {
        return GetFilterUsersUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetEventDetailsUseCase(repository: EventsRepository): GetEventDetailsUseCase {
        return GetEventDetailsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetEventCategoriesUseCase(repository: EventsRepository): GetEventCategoriesUseCase {
        return GetEventCategoriesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetEventRulesUseCase(repository: EventsRepository): GetEventRulesUseCase {
        return GetEventRulesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetEventLogsUseCase(repository: EventsRepository): GetEventLogsUseCase {
        return GetEventLogsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetEventsCountUseCase(repository: EventsRepository): GetEventsCountUseCase {
        return GetEventsCountUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetAppEventsUseCase(repository: EventsRepository): GetAppEventsUseCase {
        return GetAppEventsUseCase(repository)
    }
}