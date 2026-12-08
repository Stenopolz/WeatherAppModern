package com.stenopolz.weatherapp.network.data.free

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WindDTO(
    @SerialName("speed")
    val speed: Float,
    @SerialName("deg")
    val deg: Int,
    @SerialName("gust")
    val gust: Float? = null,
)
