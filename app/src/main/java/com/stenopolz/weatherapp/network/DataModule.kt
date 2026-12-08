package com.stenopolz.weatherapp.network

import com.stenopolz.weatherapp.domain.CitySearchRepository
import com.stenopolz.weatherapp.domain.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindWeatherRepository(
        weatherRepositoryImpl: WeatherRepositoryImpl
    ): WeatherRepository

    @Binds
    abstract fun bindCitySearchRepository(
        citySearchRepositoryImpl: CitySearchRepositoryImpl
    ): CitySearchRepository
}
