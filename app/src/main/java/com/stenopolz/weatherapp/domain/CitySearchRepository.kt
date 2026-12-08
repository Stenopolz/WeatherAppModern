package com.stenopolz.weatherapp.domain

import com.stenopolz.weatherapp.domain.data.City

interface CitySearchRepository {
    suspend fun search(query: String): Result<List<City>>
}
