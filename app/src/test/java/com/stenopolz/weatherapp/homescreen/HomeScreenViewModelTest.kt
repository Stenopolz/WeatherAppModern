package com.stenopolz.weatherapp.homescreen

import app.cash.turbine.test
import com.stenopolz.weatherapp.domain.CitiesRepository
import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import io.kotest.matchers.shouldBe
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

    val citiesFlow = MutableSharedFlow<List<City>>()
    val citiesRepository = mockk<CitiesRepository>().apply {
        every { getCities() } returns citiesFlow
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
    fun `when cities are emitted then state is updated`() = runTest {
        viewModel.getState().test {
            skipItems(1)
            advanceUntilIdle()

            citiesFlow.emit(listOf(City("New York", LatLon(40.7128, -74.0060))))

            advanceUntilIdle()
            val result = awaitItem()
            result shouldBe HomeState.Success(listOf("New York"))

            cancelAndIgnoreRemainingEvents()
        }
    }
}