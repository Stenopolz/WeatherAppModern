package com.stenopolz.weatherapp.homescreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stenopolz.weatherapp.domain.CitiesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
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
    citiesRepository: CitiesRepository,
) : ViewModel() {
    private val state = citiesRepository.getCities().map {
        HomeState.Success(it.map { city -> city.name })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = HomeState.Loading,
    )

    private val actions = MutableSharedFlow<HomeAction>()
    fun getActions(): Flow<HomeAction> = actions

    fun getState(): StateFlow<HomeState> = state

    fun onCityClicked(city: String) {
        viewModelScope.launch {
            actions.emit(HomeAction.ShowCity(city))
        }
    }

    fun onTimerClicked() {
        viewModelScope.launch {
            actions.emit(HomeAction.ShowTimer)
        }
    }
}