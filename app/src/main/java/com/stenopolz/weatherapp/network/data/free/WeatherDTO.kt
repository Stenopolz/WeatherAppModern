package com.stenopolz.weatherapp.network.data.free

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherDTO(
    @SerialName("temp")
    val temperature: Float,
    @SerialName("feels_like")
    val feelsLikeTemperature: Float,
    @SerialName("temp_min")
    val tempMin: Float,
    @SerialName("temp_max")
    val tempMax: Float,
    @SerialName("pressure")
    val pressure: Float,
    @SerialName("humidity")
    val humidity: Float,
    @SerialName("sea_level")
    val seaLevelPressure: Float? = null,
    @SerialName("grnd_level")
    val groundLevelPressure: Float? = null,
)
