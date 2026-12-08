package com.stenopolz.weatherapp.network.data.free

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DetailsDTO(
    @SerialName("sunrise")
    val sunriseTimestamp: Long,
    @SerialName("sunset")
    val sunsetTimestamp: Long,
)
