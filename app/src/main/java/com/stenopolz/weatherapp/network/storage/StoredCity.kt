package com.stenopolz.weatherapp.network.storage

import kotlinx.serialization.Serializable

@Serializable
data class StoredCity(
    val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val country: String? = null,
    val state: String? = null,
)
