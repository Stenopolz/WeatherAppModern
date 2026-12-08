package com.stenopolz.weatherapp.homescreen

sealed interface HomeState {
    data object Loading : HomeState
    data object Empty : HomeState
    data class Success(
        val cities: List<CityItem>
    ) : HomeState
}

data class CityItem(
    val id: String,
    val name: String,
)
