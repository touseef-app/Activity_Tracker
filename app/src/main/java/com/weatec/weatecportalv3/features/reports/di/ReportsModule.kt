package com.weatec.weatecportalv3.features.reports.di

import android.content.Context
import com.weatec.weatecportalv3.features.reports.data.ReportsRepositoryImpl
import com.weatec.weatecportalv3.features.reports.data.api.ReportsService
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportAltIncidentContactsUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.ExportCsvUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetAltIncidentContactsPaginatedUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetAltIncidentContactsUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetAppListReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetCommentRequestUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetCurrentUserReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetReportTypesUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetIncidentAnalysisReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetIncidentCountWmrcGroupUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetOpenIncidentsPerWmrcUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetProcessedIncidentsReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetProcessedLocalIncidentsReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetReviewsByCongregationUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetScoreAdjReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetSpecificAppUserReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetSystemReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetUrlsVsIncidentsReportUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetUsersWithDevicesUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetWmrcAvgResponseTimeUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.GetWmrcResponseTimeUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import com.weatec.weatecportalv3.features.reports.domain.usecase.UpdateContactNotificationUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.Retrofit
import javax.inject.Named


@Module
@InstallIn(ViewModelComponent::class)
object ReportsModule {

    @Provides
    fun provideReportsService(
        @Named("Retrofit") retrofit: Retrofit
    ): ReportsService {
        return retrofit.create(ReportsService::class.java)
    }


    @Provides
    fun provideReportsRepository(
        @ApplicationContext context: Context,
        service: ReportsService
    ): ReportsRepository {
        return ReportsRepositoryImpl(
            context = context,
            service = service
        )
    }

    @Provides
    fun provideGetReportTypesUseCase(repository: ReportsRepository): GetReportTypesUseCase {
        return GetReportTypesUseCase(repository = repository)
    }

    @Provides
    fun provideGetIncidentAnalysisReportUseCase(repository: ReportsRepository): GetIncidentAnalysisReportUseCase {
        return GetIncidentAnalysisReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetScoreAdjReportUseCase(repository: ReportsRepository): GetScoreAdjReportUseCase {
        return GetScoreAdjReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetGetWmrcResponseTimeUseCase(repository: ReportsRepository): GetWmrcResponseTimeUseCase {
        return GetWmrcResponseTimeUseCase(repository = repository)
    }

    @Provides
    fun provideGetUsersWithDevicesUseCase(repository: ReportsRepository): GetUsersWithDevicesUseCase {
        return GetUsersWithDevicesUseCase(repository = repository)
    }

    @Provides
    fun provideGetReviewsByCongregationUseCase(repository: ReportsRepository): GetReviewsByCongregationUseCase {
        return GetReviewsByCongregationUseCase(repository = repository)
    }

    @Provides
    fun provideExportCsvUseCase(repository: ReportsRepository): ExportCsvUseCase {
        return ExportCsvUseCase(repository = repository)
    }

    @Provides
    fun provideGetProcessedIncidentsReportUseCase(repository: ReportsRepository): GetProcessedIncidentsReportUseCase {
        return GetProcessedIncidentsReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetCurrentUserReportUseCase(repository: ReportsRepository): GetCurrentUserReportUseCase {
        return GetCurrentUserReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetSystemReportUseCase(repository: ReportsRepository): GetSystemReportUseCase {
        return GetSystemReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetAltIncidentContactsUseCase(repository: ReportsRepository): GetAltIncidentContactsUseCase {
        return GetAltIncidentContactsUseCase(repository = repository)
    }

    @Provides
    fun provideGetAltIncidentContactsPaginatedUseCase(repository: ReportsRepository): GetAltIncidentContactsPaginatedUseCase {
        return GetAltIncidentContactsPaginatedUseCase(repository = repository)
    }

    @Provides
    fun provideExportAltIncidentContactsUseCase(repository: ReportsRepository): ExportAltIncidentContactsUseCase {
        return ExportAltIncidentContactsUseCase(repository = repository)
    }

    @Provides
    fun provideUpdateContactNotificationUseCase(repository: ReportsRepository): UpdateContactNotificationUseCase {
        return UpdateContactNotificationUseCase(repository = repository)
    }

    @Provides
    fun provideGetProcessedLocalIncidentsReportUseCase(repository: ReportsRepository): GetProcessedLocalIncidentsReportUseCase {
        return GetProcessedLocalIncidentsReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetSpecificAppUserReportUseCase(repository: ReportsRepository): GetSpecificAppUserReportUseCase {
        return GetSpecificAppUserReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetAppListReportUseCase(repository: ReportsRepository): GetAppListReportUseCase {
        return GetAppListReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetUrlsVsIncidentsReportUseCase(repository: ReportsRepository): GetUrlsVsIncidentsReportUseCase {
        return GetUrlsVsIncidentsReportUseCase(repository = repository)
    }

    @Provides
    fun provideGetWmrcAvgResponseTimeUseCase(repository: ReportsRepository): GetWmrcAvgResponseTimeUseCase {
        return GetWmrcAvgResponseTimeUseCase(repository = repository)
    }

    @Provides
    fun provideGetCommentRequestUseCase(repository: ReportsRepository): GetCommentRequestUseCase {
        return GetCommentRequestUseCase(repository = repository)
    }

    @Provides
    fun provideGetOpenIncidentsPerWmrcUseCase(repository: ReportsRepository): GetOpenIncidentsPerWmrcUseCase {
        return GetOpenIncidentsPerWmrcUseCase(repository = repository)
    }
    @Provides
    fun provideGetIncidentCountWmrcGroupUseCase(repository: ReportsRepository): GetIncidentCountWmrcGroupUseCase {
        return GetIncidentCountWmrcGroupUseCase(repository = repository)
    }

    @Provides
    fun provideSendEmailUseCase(repository: ReportsRepository): SendEmailUseCase {
        return SendEmailUseCase(repository = repository)
    }

}