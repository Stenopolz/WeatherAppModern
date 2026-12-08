package com.stenopolz.weatherapp.homescreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stenopolz.weatherapp.domain.CitiesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val citiesRepository: CitiesRepository,
) : ViewModel() {
    private val state = citiesRepository.getCities().map { cities ->
        if (cities.isEmpty()) {
            HomeState.Empty
        } else {
            HomeState.Success(cities.map { city -> CityItem(id = city.id, name = city.name) })
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = HomeState.Loading,
    )

    private val actions = MutableSharedFlow<HomeAction>()
    fun getActions(): Flow<HomeAction> = actions

    fun getState(): StateFlow<HomeState> = state

    fun onCityClicked(cityId: String) {
        viewModelScope.launch {
            actions.emit(HomeAction.ShowCity(cityId))
        }
    }

    fun onAddCityClicked() {
        viewModelScope.launch {
            actions.emit(HomeAction.OpenAddCity)
        }
    }

    fun onRemoveCity(cityId: String) {
        viewModelScope.launch {
            citiesRepository.removeCity(cityId)
        }
    }
}
