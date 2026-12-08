package com.stenopolz.weatherapp.addcityscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stenopolz.weatherapp.domain.CitiesRepository
import com.stenopolz.weatherapp.domain.CitySearchRepository
import com.stenopolz.weatherapp.domain.data.City
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

const val MIN_QUERY_LENGTH = 2
const val SEARCH_DEBOUNCE_MS = 300L

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddCityViewModel @Inject constructor(
    private val citiesRepository: CitiesRepository,
    private val citySearchRepository: CitySearchRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val retryRequests = MutableStateFlow(0)

    private val searchResult: Flow<SearchResult> = combine(
        query.debounce(SEARCH_DEBOUNCE_MS).map { it.trim() }.distinctUntilChanged(),
        retryRequests,
    ) { text, _ -> text }
        .flatMapLatest { text ->
            if (text.length < MIN_QUERY_LENGTH) {
                flowOf<SearchResult>(SearchResult.Idle)
            } else {
                flow<SearchResult> {
                    emit(SearchResult.Loading)
                    emit(
                        citySearchRepository.search(text).fold(
                            onSuccess = { SearchResult.Found(it) },
                            onFailure = { SearchResult.Failed(it.message ?: "Search failed") },
                        )
                    )
                }
            }
        }

    private val state: StateFlow<AddCityState> = combine(
        searchResult,
        citiesRepository.getCities().map { cities -> cities.map { it.id }.toSet() },
    ) { result, savedIds ->
        when (result) {
            SearchResult.Idle -> AddCityState.Idle
            SearchResult.Loading -> AddCityState.Loading
            is SearchResult.Failed -> AddCityState.Error(result.message)
            is SearchResult.Found ->
                if (result.cities.isEmpty()) {
                    AddCityState.NoResults
                } else {
                    AddCityState.Results(
                        result.cities.map { CitySearchItem(it, alreadyAdded = it.id in savedIds) }
                    )
                }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AddCityState.Idle,
    )

    private val actions = MutableSharedFlow<AddCityAction>()

    fun getActions(): Flow<AddCityAction> = actions

    fun getState(): StateFlow<AddCityState> = state

    fun getQuery(): StateFlow<String> = query

    fun onQueryChanged(text: String) {
        query.value = text
    }

    fun onRetry() {
        retryRequests.value++
    }

    fun onCitySelected(city: City) {
        viewModelScope.launch {
            if (citiesRepository.getCityById(city.id) == null) {
                citiesRepository.addCity(city)
            }
            actions.emit(AddCityAction.Back)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            actions.emit(AddCityAction.Back)
        }
    }

    private sealed interface SearchResult {
        data object Idle : SearchResult
        data object Loading : SearchResult
        data class Found(val cities: List<City>) : SearchResult
        data class Failed(val message: String) : SearchResult
    }
}
