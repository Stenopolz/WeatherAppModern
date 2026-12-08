package com.stenopolz.weatherapp.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.stenopolz.weatherapp.detailsscreen.addDetailsScreenDestination
import com.stenopolz.weatherapp.detailsscreen.navigateToDetailsScreen
import com.stenopolz.weatherapp.homescreen.HomeScreenDestination
import com.stenopolz.weatherapp.homescreen.addHomeScreenDestination
import com.stenopolz.weatherapp.timerscreen.addTimerScreenDestination
import com.stenopolz.weatherapp.timerscreen.navigateToTimerScreen
import com.stenopolz.weatherapp.ui.theme.WeatherAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = HomeScreenDestination,
                ) {
                    addHomeScreenDestination(
                        navigateToDetailsScreen = navController::navigateToDetailsScreen,
                        navigateToTimerScreen = navController::navigateToTimerScreen,
                    )
                    addDetailsScreenDestination(
                        navigateBack = navController::navigateUp
                    )
                    addTimerScreenDestination(
                        navigateBack = navController::navigateUp
                    )
                }
            }
        }
    }
}