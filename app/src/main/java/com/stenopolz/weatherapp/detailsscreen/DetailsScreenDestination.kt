package com.stenopolz.weatherapp.detailsscreen

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable


@Serializable
data class DetailsScreenDestination(
    val cityId: String,
)

fun NavGraphBuilder.addDetailsScreenDestination(
    navigateBack: () -> Unit,
) {
    composable<DetailsScreenDestination> {
        DetailsScreenView(
            viewModel = hiltViewModel(),
            onNavigateBack = navigateBack
        )
    }
}

fun NavHostController.navigateToDetailsScreen(cityId: String) {
    navigate(DetailsScreenDestination(cityId))
}