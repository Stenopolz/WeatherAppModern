package com.stenopolz.weatherapp.homescreen

sealed interface HomeState {
    data object Loading : HomeState
    data class Success(
        val cities: List<String>
    ) : HomeState
}