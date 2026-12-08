package com.stenopolz.weatherapp.network

import com.stenopolz.weatherapp.BuildConfig
import com.stenopolz.weatherapp.network.api.GeocodingAPI
import com.stenopolz.weatherapp.network.api.WeatherAPI
import com.stenopolz.weatherapp.network.api.WeatherOneCallAPI
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

@Module
@InstallIn(ActivityRetainedComponent::class)
class NetworkModule {
    private val defaultTimeout = 10L
    private val baseUrl = "https://api.openweathermap.org/"

    @Provides
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .writeTimeout(defaultTimeout, TimeUnit.SECONDS)
        .connectTimeout(defaultTimeout, TimeUnit.SECONDS)
        .readTimeout(defaultTimeout, TimeUnit.SECONDS)
        .addInterceptor(ApiKeyInterceptor(BuildConfig.OPENWEATHER_API_KEY))
        .addNetworkInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(
            json.asConverterFactory(
                "application/json; charset=utf-8".toMediaType()
            )
        )
        .client(okHttpClient)
        .build()

    @Provides
    fun provideWeatherOneCallApi(retrofit: Retrofit): WeatherOneCallAPI =
        retrofit.create(WeatherOneCallAPI::class.java)

    @Provides
    fun provideWeatherApi(retrofit: Retrofit): WeatherAPI =
        retrofit.create(WeatherAPI::class.java)

    @Provides
    fun provideGeocodingApi(retrofit: Retrofit): GeocodingAPI =
        retrofit.create(GeocodingAPI::class.java)
}
