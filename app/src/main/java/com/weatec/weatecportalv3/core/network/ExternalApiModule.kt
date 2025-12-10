package com.weatec.weatecportalv3.core.network

import com.weatec.weatecportalv3.core.data.api.ExternalApiService
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.utils.AppConstants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ExternalApiModule {

    @Provides
    @Singleton
    @Named("externalClient")
    fun provideExternalOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Singleton
    @Provides
    @Named("externalRetrofit")
    fun provideExternalRetrofit(@Named("externalClient") client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://dummy.com/") // Dummy, overridden by @Url
        .client(client)
        .addConverterFactory(ScalarsConverterFactory.create())
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Singleton
    @Provides
    @Named("externalApi")
    fun provideExternalApiService(@Named("externalRetrofit") retrofit: Retrofit): ExternalApiService =
        retrofit.create(ExternalApiService::class.java)
}