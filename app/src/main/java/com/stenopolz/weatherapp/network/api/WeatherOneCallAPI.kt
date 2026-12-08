package com.stenopolz.weatherapp.network.api

import com.stenopolz.weatherapp.network.data.onecall.WeatherOneCallResponseDTO
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherOneCallAPI {
    @GET("data/4.0/onecall/current")
    suspend fun getCurrentWeather(
        @Query("lat")
        lat: Double,
        @Query("lon")
        lon: Double,
        @Query("units")
        units: String = "metric",
        @Query("lang")
        lang: String = "en",
        @Query("appid")
        appId: String,
    ): WeatherOneCallResponseDTO
}