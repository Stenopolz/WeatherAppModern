package com.stenopolz.weatherapp.domain

import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import kotlinx.coroutines.flow.Flow

interface CitiesRepository {
    fun getCities(): Flow<List<City>>
    fun getCityByName(name: String): City?
}