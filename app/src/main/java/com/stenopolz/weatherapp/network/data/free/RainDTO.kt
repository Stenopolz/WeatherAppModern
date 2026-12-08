package com.stenopolz.weatherapp.network.data.free

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RainDTO(
    @SerialName("1h")
    val amountOfRainLast1h: Float? = null,
    @SerialName("3h")
    val amountOfRainLast3h: Float? = null,
)
