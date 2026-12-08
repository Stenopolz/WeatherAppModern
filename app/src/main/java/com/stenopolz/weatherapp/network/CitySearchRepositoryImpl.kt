package com.stenopolz.weatherapp.network

import com.stenopolz.weatherapp.domain.CitySearchRepository
import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import com.stenopolz.weatherapp.domain.data.cityId
import com.stenopolz.weatherapp.network.api.GeocodingAPI
import com.stenopolz.weatherapp.network.data.geo.GeoLocationDTO
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class CitySearchRepositoryImpl @Inject constructor(
    private val geocodingAPI: GeocodingAPI,
) : CitySearchRepository {

    override suspend fun search(query: String): Result<List<City>> =
        try {
            Result.success(
                geocodingAPI.search(query)
                    .map { it.toCity() }
                    .distinctBy { it.id }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private fun GeoLocationDTO.toCity(): City {
        val location = LatLon(lat = lat, lon = lon)
        return City(
            id = cityId(location),
            name = name,
            location = location,
            country = country,
            state = state,
        )
    }
}
