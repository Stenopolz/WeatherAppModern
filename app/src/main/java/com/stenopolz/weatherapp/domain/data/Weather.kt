package com.stenopolz.weatherapp.domain.data

data class Weather(
    val cityName: String,
    val temperature: Float,
    val feelsLikeTemperature: Float,
    val description: String,
    val imageUrl: String
)
