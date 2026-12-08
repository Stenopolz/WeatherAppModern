package com.stenopolz.weatherapp.addcityscreen

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
object AddCityDestination

fun NavGraphBuilder.addAddCityDestination(
    navigateBack: () -> Unit,
) {
    composable<AddCityDestination> {
        AddCityView(
            viewModel = hiltViewModel(),
            onNavigateBack = navigateBack,
        )
    }
}

fun NavHostController.navigateToAddCityScreen() {
    navigate(AddCityDestination)
}
