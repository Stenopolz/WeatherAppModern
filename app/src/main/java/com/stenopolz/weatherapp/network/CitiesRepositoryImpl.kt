package com.stenopolz.weatherapp.network

import androidx.datastore.core.DataStore
import com.stenopolz.weatherapp.domain.CitiesRepository
import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import com.stenopolz.weatherapp.network.storage.StoredCity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CitiesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<List<StoredCity>>,
) : CitiesRepository {

    override fun getCities(): Flow<List<City>> =
        dataStore.data.map { stored -> stored.map { it.toCity() } }

    override suspend fun getCityById(id: String): City? =
        dataStore.data.first().find { it.id == id }?.toCity()

    override suspend fun addCity(city: City) {
        dataStore.updateData { stored ->
            if (stored.any { it.id == city.id }) stored else stored + city.toStored()
        }
    }

    override suspend fun removeCity(id: String) {
        dataStore.updateData { stored -> stored.filterNot { it.id == id } }
    }

    private fun StoredCity.toCity() = City(
        id = id,
        name = name,
        location = LatLon(lat = lat, lon = lon),
        country = country,
        state = state,
    )

    private fun City.toStored() = StoredCity(
        id = id,
        name = name,
        lat = location.lat,
        lon = location.lon,
        country = country,
        state = state,
    )
}
