package com.stenopolz.weatherapp.network.data.geo

import kotlinx.serialization.Serializable

@Serializable
data class GeoLocationDTO(
    val name: String,
    val lat: Double,
    val lon: Double,
    val country: String? = null,
    val state: String? = null,
)
