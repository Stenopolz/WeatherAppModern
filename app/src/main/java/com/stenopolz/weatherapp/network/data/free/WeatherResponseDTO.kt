package com.stenopolz.weatherapp.network.data.free

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponseDTO(
    @SerialName("coord")
    val coordinates: LatLonDTO,
    @SerialName("weather")
    val weather: List<WeatherConditionDTO>,
    @SerialName("main")
    val mainWeather: WeatherDTO,
    @SerialName("visibility")
    val visibility: Int,
    @SerialName("wind")
    val wind: WindDTO,
    @SerialName("clouds")
    val clouds: CloudsDTO,
    @SerialName("rain")
    val rain: RainDTO? = null,
    @SerialName("snow")
    val snow: SnowDTO? = null,
    @SerialName("sys")
    val details: DetailsDTO
)
