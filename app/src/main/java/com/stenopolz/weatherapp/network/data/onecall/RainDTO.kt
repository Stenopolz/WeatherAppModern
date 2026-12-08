package com.stenopolz.weatherapp.network.data.onecall

import kotlinx.serialization.Serializable

@Serializable
data class RainDTO(
    val oneHour: Double?,
)
