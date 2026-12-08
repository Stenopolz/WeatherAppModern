package com.stenopolz.weatherapp.addcityscreen

import com.stenopolz.weatherapp.domain.data.City

sealed interface AddCityState {
    data object Idle : AddCityState
    data object Loading : AddCityState
    data class Results(
        val items: List<CitySearchItem>,
    ) : AddCityState

    data object NoResults : AddCityState
    data class Error(
        val message: String,
    ) : AddCityState
}

data class CitySearchItem(
    val city: City,
    val alreadyAdded: Boolean,
) {
    val id: String get() = city.id
    val name: String get() = city.name

    /** "State, Country", skipping parts that are missing. Null when both are missing. */
    val subtitle: String?
        get() = listOfNotNull(city.state, city.country)
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .ifEmpty { null }
}
