package com.stenopolz.weatherapp.addcityscreen

sealed interface AddCityAction {
    data object Back : AddCityAction
}
