package com.stenopolz.weatherapp.addcityscreen

import app.cash.turbine.test
import com.stenopolz.weatherapp.domain.CitiesRepository
import com.stenopolz.weatherapp.domain.CitySearchRepository
import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import com.stenopolz.weatherapp.domain.data.cityId
import com.stenopolz.weatherapp.homescreen.MainDispatcherRule
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AddCityViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun city(name: String, lat: Double, lon: Double) =
        LatLon(lat, lon).let { City(cityId(it), name, it, country = "FR") }

    private val paris = city("Paris", 48.8589, 2.3200)
    private val parisTexas = city("Paris", 33.6618, -95.5555)

    private val savedCities = MutableStateFlow<List<City>>(emptyList())
    private val citiesRepository = mockk<CitiesRepository>().apply {
        every { getCities() } returns savedCities
        coEvery { getCityById(any()) } answers { savedCities.value.find { it.id == firstArg() } }
        coEvery { addCity(any()) } answers { savedCities.value = savedCities.value + firstArg<City>() }
    }
    private val searchRepository = mockk<CitySearchRepository>()

    private val viewModel by lazy { AddCityViewModel(citiesRepository, searchRepository) }

    /** Keeps the state flow collected so stateIn(WhileSubscribed) runs the pipeline. */
    private fun TestScope.collectState() {
        backgroundScope.launch { viewModel.getState().collect {} }
    }

    @Test
    fun `a query shorter than 2 letters stays Idle and does not search`() = runTest {
        collectState()
        viewModel.onQueryChanged("P")
        advanceUntilIdle()

        viewModel.getState().value shouldBe AddCityState.Idle
        coVerify(exactly = 0) { searchRepository.search(any()) }
    }

    @Test
    fun `rapid typing searches only the last query, once`() = runTest {
        coEvery { searchRepository.search(any()) } returns Result.success(listOf(paris))
        collectState()

        viewModel.onQueryChanged("Pa")
        advanceTimeBy(100)
        viewModel.onQueryChanged("Par")
        advanceTimeBy(100)
        viewModel.onQueryChanged("Paris")
        advanceUntilIdle()

        coVerify(exactly = 1) { searchRepository.search(any()) }
        coVerify(exactly = 1) { searchRepository.search("Paris") }
    }

    @Test
    fun `shows Loading then Results with already added cities marked`() = runTest {
        savedCities.value = listOf(paris)
        coEvery { searchRepository.search("Paris") } returns Result.success(listOf(paris, parisTexas))

        viewModel.getState().test {
            awaitItem() shouldBe AddCityState.Idle
            viewModel.onQueryChanged("Paris")
            advanceUntilIdle()

            awaitItem() shouldBe AddCityState.Loading
            awaitItem() shouldBe AddCityState.Results(
                listOf(
                    CitySearchItem(paris, alreadyAdded = true),
                    CitySearchItem(parisTexas, alreadyAdded = false),
                )
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `empty search result shows NoResults`() = runTest {
        coEvery { searchRepository.search(any()) } returns Result.success(emptyList())
        collectState()

        viewModel.onQueryChanged("Xyzzy")
        advanceUntilIdle()

        viewModel.getState().value shouldBe AddCityState.NoResults
    }

    @Test
    fun `failure shows Error and retry searches again`() = runTest {
        coEvery { searchRepository.search("Paris") } returns Result.failure(IOException("offline"))
        collectState()

        viewModel.onQueryChanged("Paris")
        advanceUntilIdle()
        viewModel.getState().value shouldBe AddCityState.Error("offline")

        coEvery { searchRepository.search("Paris") } returns Result.success(listOf(paris))
        viewModel.onRetry()
        advanceUntilIdle()

        viewModel.getState().value shouldBe AddCityState.Results(
            listOf(CitySearchItem(paris, alreadyAdded = false))
        )
        coVerify(exactly = 2) { searchRepository.search("Paris") }
    }

    @Test
    fun `selecting a city adds it and goes back`() = runTest {
        viewModel.getActions().test {
            viewModel.onCitySelected(paris)
            advanceUntilIdle()

            awaitItem() shouldBe AddCityAction.Back
        }
        coVerify(exactly = 1) { citiesRepository.addCity(paris) }
    }

    @Test
    fun `selecting an already added city does not add it again`() = runTest {
        savedCities.value = listOf(paris)

        viewModel.getActions().test {
            viewModel.onCitySelected(paris)
            advanceUntilIdle()

            awaitItem() shouldBe AddCityAction.Back
        }
        coVerify(exactly = 0) { citiesRepository.addCity(any()) }
    }

    @Test
    fun `back emits Back`() = runTest {
        viewModel.getActions().test {
            viewModel.onBackClicked()
            advanceUntilIdle()
            awaitItem() shouldBe AddCityAction.Back
        }
    }
}
