package com.stenopolz.weatherapp.network.data.onecall

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherOneCallResponseDTO(
    val lat: Int,
    val lon: Int,
    val timezone: String,
    @SerialName("timezone_offset")
    val timezoneOffset: Int,
    val data: List<WeatherDataDTO>
)
