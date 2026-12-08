package com.stenopolz.weatherapp.homescreen

import app.cash.turbine.test
import com.stenopolz.weatherapp.domain.CitiesRepository
import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import com.stenopolz.weatherapp.domain.data.cityId
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeScreenViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val newYorkLocation = LatLon(40.7128, -74.0060)
    private val newYork = City(cityId(newYorkLocation), "New York", newYorkLocation)

    val citiesFlow = MutableSharedFlow<List<City>>()
    val citiesRepository = mockk<CitiesRepository>().apply {
        every { getCities() } returns citiesFlow
        coEvery { removeCity(any()) } returns Unit
    }
    lateinit var viewModel: HomeScreenViewModel

    @Before
    fun setup() {
        viewModel = HomeScreenViewModel(citiesRepository)
    }

    @Test
    fun `getState returns Loading initially`() = runTest {
        val state = viewModel.getState().value
        state shouldBe HomeState.Loading
    }

    @Test
    fun `when cities are emitted then state is Success with city items`() = runTest {
        viewModel.getState().test {
            skipItems(1)
            advanceUntilIdle()

            citiesFlow.emit(listOf(newYork))

            advanceUntilIdle()
            awaitItem() shouldBe HomeState.Success(listOf(CityItem(newYork.id, "New York")))

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when the city list is empty then state is Empty`() = runTest {
        viewModel.getState().test {
            skipItems(1)
            advanceUntilIdle()

            citiesFlow.emit(emptyList())

            advanceUntilIdle()
            awaitItem() shouldBe HomeState.Empty

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onCityClicked emits ShowCity with the city id`() = runTest {
        viewModel.getActions().test {
            viewModel.onCityClicked(newYork.id)
            advanceUntilIdle()
            awaitItem() shouldBe HomeAction.ShowCity(newYork.id)
        }
    }

    @Test
    fun `onAddCityClicked emits OpenAddCity`() = runTest {
        viewModel.getActions().test {
            viewModel.onAddCityClicked()
            advanceUntilIdle()
            awaitItem() shouldBe HomeAction.OpenAddCity
        }
    }

    @Test
    fun `onRemoveCity removes the city from the repository`() = runTest {
        viewModel.onRemoveCity(newYork.id)
        advanceUntilIdle()
        coVerify(exactly = 1) { citiesRepository.removeCity(newYork.id) }
    }
}
