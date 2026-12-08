package com.stenopolz.weatherapp.network.api

import com.stenopolz.weatherapp.network.data.geo.GeoLocationDTO
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingAPI {
    @GET("geo/1.0/direct")
    suspend fun search(
        @Query("q")
        query: String,
        @Query("limit")
        limit: Int = 5,
    ): List<GeoLocationDTO>
}
