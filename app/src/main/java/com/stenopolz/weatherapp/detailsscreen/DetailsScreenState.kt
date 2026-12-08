package com.stenopolz.weatherapp.detailsscreen

import com.stenopolz.weatherapp.domain.data.Weather

sealed interface DetailsScreenState {
    data object Loading : DetailsScreenState

    data class Success(
        val weather: Weather,
    ) : DetailsScreenState

    data class Error(
        val message: String,
    ) : DetailsScreenState
}