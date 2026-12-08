package com.stenopolz.weatherapp.network

import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import com.stenopolz.weatherapp.network.api.GeocodingAPI
import com.stenopolz.weatherapp.network.data.geo.GeoLocationDTO
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class CitySearchRepositoryImplTest {
    private val api = mockk<GeocodingAPI>()
    private val repository = CitySearchRepositoryImpl(api)

    @Test
    fun `maps results to cities, keeping a missing state as null`() = runTest {
        coEvery { api.search("Paris", any()) } returns listOf(
            GeoLocationDTO("Paris", 48.8588897, 2.3200410, country = "FR", state = "Ile-de-France"),
            GeoLocationDTO("Paris", 33.6617962, -95.5555130, country = "US"),
        )

        repository.search("Paris").getOrThrow() shouldBe listOf(
            City("48.8589,2.3200", "Paris", LatLon(48.8588897, 2.3200410), "FR", "Ile-de-France"),
            City("33.6618,-95.5555", "Paris", LatLon(33.6617962, -95.5555130), "US", null),
        )
    }

    @Test
    fun `results with the same id are listed once`() = runTest {
        coEvery { api.search("London", any()) } returns listOf(
            GeoLocationDTO("London", 51.5073219, -0.1276474, country = "GB", state = "England"),
            GeoLocationDTO("City of London", 51.50731, -0.12761, country = "GB", state = "England"),
        )

        val cities = repository.search("London").getOrThrow()
        cities.size shouldBe 1
        cities.first().name shouldBe "London"
    }

    @Test
    fun `api failure returns a failed result`() = runTest {
        coEvery { api.search(any(), any()) } throws IOException("offline")

        val result = repository.search("Paris")
        result.isFailure shouldBe true
        result.exceptionOrNull()?.message shouldBe "offline"
    }
}
