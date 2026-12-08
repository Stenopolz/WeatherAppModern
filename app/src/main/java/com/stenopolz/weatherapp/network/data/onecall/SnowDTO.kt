package com.stenopolz.weatherapp.network.data.onecall

import kotlinx.serialization.Serializable

@Serializable
data class SnowDTO(
    val oneHour: Double?,
)
