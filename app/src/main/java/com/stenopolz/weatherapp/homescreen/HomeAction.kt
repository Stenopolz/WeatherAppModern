package com.stenopolz.weatherapp.homescreen

sealed interface HomeAction {
    data class ShowCity(val cityName: String) : HomeAction
    data object ShowTimer : HomeAction
}