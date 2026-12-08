package com.stenopolz.weatherapp.timerscreen

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable


@Serializable
object TimerScreenDestination

fun NavGraphBuilder.addTimerScreenDestination(
    navigateBack: () -> Unit,
) {
    composable<TimerScreenDestination> {
        TimerScreenView(
            viewModel = hiltViewModel(),
            onNavigateBack = navigateBack
        )
    }
}

fun NavHostController.navigateToTimerScreen() {
    navigate(TimerScreenDestination)
}