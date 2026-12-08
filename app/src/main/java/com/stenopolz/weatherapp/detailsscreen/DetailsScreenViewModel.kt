package com.stenopolz.weatherapp.detailsscreen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.stenopolz.weatherapp.domain.CitiesRepository
import com.stenopolz.weatherapp.domain.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    citiesRepository: CitiesRepository,
    weatherRepository: WeatherRepository,
) : ViewModel() {
    val cityName: String = savedStateHandle.toRoute<DetailsScreenDestination>().cityName

    private val state = MutableStateFlow<DetailsScreenState>(DetailsScreenState.Loading)

    private val actions = MutableSharedFlow<DetailsScreenAction>()

    fun getActions(): Flow<DetailsScreenAction> = actions

    fun getState(): StateFlow<DetailsScreenState> = state

    init {
        viewModelScope.launch {
            val city = citiesRepository.getCityByName(cityName)
            if (city != null) {
                weatherRepository.getWeather(city).fold(
                    onSuccess = { weather ->
                        state.value = DetailsScreenState.Success(weather)
                    },
                    onFailure = { error ->
                        state.value = DetailsScreenState.Error(error.message ?: "Unknown error")
                    }
                )
            } else {
                state.value = DetailsScreenState.Error("City not found")
            }
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            actions.emit(DetailsScreenAction.Back)
        }
    }
}