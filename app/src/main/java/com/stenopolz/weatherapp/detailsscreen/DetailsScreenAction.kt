package com.stenopolz.weatherapp.detailsscreen

sealed interface DetailsScreenAction {
    data object Back : DetailsScreenAction
}