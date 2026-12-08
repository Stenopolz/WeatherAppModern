package com.stenopolz.weatherapp.homescreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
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
    navigateToAddCityScreen: () -> Unit,
    viewModel: HomeScreenViewModel,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.getActions().collect { action ->
                    when (action) {
                        is HomeAction.ShowCity -> {
                            navigateToDetailsScreen(action.cityId)
                        }

                        is HomeAction.OpenAddCity -> {
                            navigateToAddCityScreen()
                        }
                    }
                }
            }
        }
    }
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::onAddCityClicked) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add city",
                )
            }
        }
    ) { paddingValues ->
        val state = viewModel.getState().collectAsStateWithLifecycle()
        when (val currentValue = state.value) {
            is HomeState.Loading -> {
                LoadingView(
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is HomeState.Empty -> {
                EmptyView(
                    modifier = Modifier.padding(paddingValues),
                    onAddCityClicked = viewModel::onAddCityClicked,
                )
            }

            is HomeState.Success -> {
                HomeScreenSuccessView(
                    modifier = Modifier.padding(paddingValues),
                    cities = currentValue.cities,
                    onCityClicked = viewModel::onCityClicked,
                    onRemoveCity = viewModel::onRemoveCity,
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
private fun EmptyView(
    modifier: Modifier = Modifier,
    onAddCityClicked: () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Add your first city")
        Button(
            onClick = onAddCityClicked,
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text(text = "Add city")
        }
    }
}

@Composable
private fun HomeScreenSuccessView(
    modifier: Modifier = Modifier,
    cities: List<CityItem>,
    onCityClicked: (String) -> Unit,
    onRemoveCity: (String) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
    ) {
        items(cities, key = { it.id }) { city ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = city.name,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onCityClicked(city.id) }
                        .padding(16.dp)
                )
                IconButton(onClick = { onRemoveCity(city.id) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove ${city.name}",
                    )
                }
            }
        }
    }
}
