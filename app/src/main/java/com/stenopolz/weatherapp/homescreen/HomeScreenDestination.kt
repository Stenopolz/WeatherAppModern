package com.stenopolz.weatherapp.homescreen

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
object HomeScreenDestination

fun NavGraphBuilder.addHomeScreenDestination(
    navigateToDetailsScreen: (String) -> Unit,
    navigateToAddCityScreen: () -> Unit,
) {
    composable<HomeScreenDestination> {
        HomeScreenView(
            viewModel = hiltViewModel(),
            navigateToDetailsScreen = navigateToDetailsScreen,
            navigateToAddCityScreen = navigateToAddCityScreen,
        )
    }
}