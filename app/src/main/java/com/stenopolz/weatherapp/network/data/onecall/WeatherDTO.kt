package com.stenopolz.weatherapp.network.data.onecall

import kotlinx.serialization.Serializable

@Serializable
data class WeatherDTO(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)
