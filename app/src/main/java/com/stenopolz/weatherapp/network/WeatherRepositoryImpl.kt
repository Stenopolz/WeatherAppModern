package com.stenopolz.weatherapp.network

import com.stenopolz.weatherapp.domain.WeatherRepository
import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.Weather
import com.stenopolz.weatherapp.network.api.WeatherAPI
import com.stenopolz.weatherapp.network.api.WeatherOneCallAPI
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val weatherOneCallAPI: WeatherOneCallAPI,
    private val weatherAPI: WeatherAPI,
) : WeatherRepository {
    override suspend fun getWeather(city: City): Result<Weather> {
        return runCatching {
            getWeatherFromFreeAPI(city)
        }
    }

    private suspend fun getWeatherFromOneCallAPI(city: City): Weather {
        val response = weatherOneCallAPI.getCurrentWeather(
            lat = city.location.lat,
            lon = city.location.lon,
            appId = "32bcd3b9c4b54609b053d0f5526b7017"
        )
        val weatherData = response.data.first()
        val weather = response.data.first().weather.first()
        return Weather(
            cityName = city.name,
            temperature = weatherData.temp,
            feelsLikeTemperature = weatherData.feelsLike,
            description = weather.description,
            imageUrl = buildIconUrlFromIconCode(weather.icon)
        )
    }

    private suspend fun getWeatherFromFreeAPI(city: City): Weather {
        val response = weatherAPI.getWeather(
            lat = city.location.lat,
            lon = city.location.lon,
            apiKey = "32bcd3b9c4b54609b053d0f5526b7017"
        )
        val weatherData = response.mainWeather
        val weather = response.weather.first()
        return Weather(
            cityName = city.name,
            temperature = weatherData.temperature,
            feelsLikeTemperature = weatherData.feelsLikeTemperature,
            description = weather.description,
            imageUrl = buildIconUrlFromIconCode(weather.iconCode)
        )
    }

    private fun buildIconUrlFromIconCode(code: String) =
        "https://openweathermap.org/img/wn/$code@4x.png"
}