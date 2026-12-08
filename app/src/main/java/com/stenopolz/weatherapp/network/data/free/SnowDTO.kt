package com.stenopolz.weatherapp.network.data.free

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SnowDTO(
    @SerialName("1h")
    val amountOfSnowLast1h: Float? = null,
    @SerialName("3h")
    val amountOfSnowLast3h: Float? = null,
)
