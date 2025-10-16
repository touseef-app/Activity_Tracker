package com.weatec.weatecportalv3.core.network

import com.weatec.weatecportalv3.BuildConfig
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton
import java.lang.reflect.Type

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("Retrofit")
    fun provideRetrofit(
        httpClient: OkHttpClient,
//        factory: Converter.Factory
    ): Retrofit {
        val gson = GsonBuilder()
//            .serializeNulls()
            .registerTypeAdapter(Boolean::class.java, FlexibleBooleanDeserializer())
            .registerTypeAdapter(Boolean::class.javaObjectType, FlexibleBooleanDeserializer())
            .registerTypeAdapter(Int::class.javaObjectType, StringOrIntAdapter())
            .registerTypeAdapter(Int::class.javaPrimitiveType, StringOrIntAdapter())
            .create()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(httpClient)
//            .addConverterFactory(/*factory*/GsonConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor { chain: Interceptor.Chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("Accept", "application/json")
                        .addHeader(
                            AppConstants.AUTHORIZATION,
                            "${AppConstants.BEARER} ${AppState.userToken}"
                        )
                        .build()
                )
            }
            .build()
    }
}

class FlexibleBooleanDeserializer : JsonDeserializer<Boolean> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): Boolean {
        return when {
            json.isJsonPrimitive -> {
                val prim = json.asJsonPrimitive
                when {
                    prim.isBoolean -> prim.asBoolean
                    prim.isNumber -> prim.asInt == 1
                    prim.isString -> prim.asString == "1" || prim.asString.equals(
                        "true",
                        ignoreCase = true
                    )

                    else -> false
                }
            }

            else -> false
        }
    }
}

class StringOrIntAdapter : JsonDeserializer<Int?> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): Int? {
        return try {
            when {
                json.isJsonNull -> null
                json.isJsonPrimitive -> {
                    val primitive = json.asJsonPrimitive
                    when {
                        primitive.isNumber -> primitive.asInt
                        primitive.isString -> primitive.asString.toIntOrNull()
                        else -> null
                    }
                }
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}