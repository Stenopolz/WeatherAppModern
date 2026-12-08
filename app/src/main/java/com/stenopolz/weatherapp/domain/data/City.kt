package com.stenopolz.weatherapp.domain.data

import java.util.Locale

data class City(
    val id: String,
    val name: String,
    val location: LatLon,
    val country: String? = null,
    val state: String? = null,
)

/** Stable id for a city: its coordinates rounded to 4 decimals. */
fun cityId(location: LatLon): String =
    String.format(Locale.US, "%.4f,%.4f", location.lat, location.lon)
