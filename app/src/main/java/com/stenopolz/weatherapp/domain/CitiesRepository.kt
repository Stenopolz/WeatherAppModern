package com.stenopolz.weatherapp.domain

import com.stenopolz.weatherapp.domain.data.City
import kotlinx.coroutines.flow.Flow

interface CitiesRepository {
    fun getCities(): Flow<List<City>>
    suspend fun getCityById(id: String): City?

    /** Appends the city to the end of the list. Does nothing if a city with the same id exists. */
    suspend fun addCity(city: City)
    suspend fun removeCity(id: String)
}
