package com.stenopolz.weatherapp.homescreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

@Composable
fun HomeScreenView(
    navigateToDetailsScreen: (String) -> Unit,
    navigateToTimerScreen: () -> Unit,
    viewModel: HomeScreenViewModel,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.getActions().collect { action ->
                    when (action) {
                        is HomeAction.ShowCity -> {
                            navigateToDetailsScreen(action.cityName)
                        }

                        is HomeAction.ShowTimer -> {
                            navigateToTimerScreen()
                        }
                    }
                }
            }
        }
    }
    Scaffold { paddingValues ->
        val state = viewModel.getState().collectAsStateWithLifecycle()
        when (val currentValue = state.value) {
            is HomeState.Loading -> {
                LoadingView(
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is HomeState.Success -> {
                HomeScreenSuccessView(
                    modifier = Modifier.padding(paddingValues),
                    cities = currentValue.cities,
                    navigateToDetailsScreen = viewModel::onCityClicked,
                    navigateToTimerScreen = viewModel::onTimerClicked,
                )
            }
        }
    }
}

@Composable
private fun LoadingView(
    modifier: Modifier = Modifier,
) {
    Text(
        text = "Loading...",
        modifier = modifier
    )
}

@Composable
private fun HomeScreenSuccessView(
    modifier: Modifier = Modifier,
    cities: List<String>,
    navigateToDetailsScreen: (String) -> Unit,
    navigateToTimerScreen: () -> Unit,
) {
    LazyColumn(
        modifier = modifier,
    ) {
        item {
            Button(onClick = navigateToTimerScreen) {
                Text(text = "Go to Timer")
            }
        }
        items(cities, key = { it }) { city ->
            Text(
                text = city,
                modifier = Modifier
                    .padding(16.dp)
                    .clickable {
                        navigateToDetailsScreen(city)
                    }
            )
        }
    }
}