package com.stenopolz.weatherapp.network.data.free

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LatLonDTO(
    @SerialName("lat")
    val lat: Double,
    @SerialName("lon")
    val lon: Double
)
