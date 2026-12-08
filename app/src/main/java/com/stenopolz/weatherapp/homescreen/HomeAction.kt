package com.stenopolz.weatherapp.homescreen

sealed interface HomeAction {
    data class ShowCity(val cityId: String) : HomeAction
    data object OpenAddCity : HomeAction
}
