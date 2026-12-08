package com.stenopolz.weatherapp.domain

import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import com.stenopolz.weatherapp.domain.data.Weather

interface WeatherRepository {
    suspend fun getWeather(city: City): Result<Weather>
}