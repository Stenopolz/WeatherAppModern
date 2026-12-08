package com.stenopolz.weatherapp.network.data.free

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CloudsDTO(
    @SerialName("all")
    val coverage: Int,
)
