package com.stenopolz.weatherapp.detailsscreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.stenopolz.weatherapp.domain.data.Weather
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreenView(
    viewModel: DetailsScreenViewModel,
    onNavigateBack: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel.getActions(), lifecycleOwner) {
        lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getActions().collect { action ->
                    when (action) {
                        is DetailsScreenAction.Back -> {
                            onNavigateBack()
                        }
                    }
                }
            }
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Weather Details")
                },
                navigationIcon = {
                    IconButton(onClick = viewModel::onBackClicked) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Localized description"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        val state = viewModel.getState().collectAsStateWithLifecycle()
        when (val currentState = state.value) {
            is DetailsScreenState.Loading -> {
                LoadingView(
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is DetailsScreenState.Success -> {
                SuccessView(
                    modifier = Modifier.padding(paddingValues),
                    weather = currentState.weather
                )
            }

            is DetailsScreenState.Error -> {
                ErrorView(
                    modifier = Modifier.padding(paddingValues),
                    errorMessage = currentState.message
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
private fun SuccessView(
    modifier: Modifier = Modifier,
    weather: Weather,
) {
    Column(
        modifier = modifier,
    ) {
        Text(
            modifier = Modifier.padding(16.dp),
            text = weather.cityName
        )
        Text(
            modifier = Modifier.padding(16.dp),
            text = "Temperature: ${weather.temperature}"
        )
        Text(
            modifier = Modifier.padding(16.dp),
            text = weather.description
        )
    }
}

@Composable
private fun ErrorView(
    modifier: Modifier = Modifier,
    errorMessage: String,
) {
    Text(
        modifier = modifier,
        text = errorMessage,
    )
}