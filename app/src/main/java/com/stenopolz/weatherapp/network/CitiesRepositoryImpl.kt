package com.stenopolz.weatherapp.network

import com.stenopolz.weatherapp.domain.CitiesRepository
import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class CitiesRepositoryImpl @Inject constructor() : CitiesRepository {
    private val cities = listOf(
        City(name = "Gothenburg", location = LatLon(lat = 57.7072326, lon = 11.9670171)),
        City(name = "Stockholm", location = LatLon(lat = 59.3251172, lon = 18.0710935)),
        City(name = "Mountain View", location = LatLon(lat = 38.0088105, lon = -122.1174648)),
        City(name = "London", location = LatLon(lat = 51.5073219, lon = -0.1276474)),
        City(name = "New York", location = LatLon(lat = 40.7127281, lon = -74.0060152)),
        City(name = "Berlin", location = LatLon(lat = 52.5170365, lon = 13.3888599))
    )

    override fun getCities(): Flow<List<City>> {
        return flowOf(cities)
    }

    override fun getCityByName(name: String): City? {
        return cities.find { it.name == name }
    }
}