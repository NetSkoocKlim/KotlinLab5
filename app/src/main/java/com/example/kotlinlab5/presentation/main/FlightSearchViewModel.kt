package com.example.kotlinlab5.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlinlab5.data.preferences.SearchPreferencesDataSource
import com.example.kotlinlab5.domain.model.Airport
import com.example.kotlinlab5.domain.model.FavoriteFlight
import com.example.kotlinlab5.domain.model.Flight
import com.example.kotlinlab5.domain.repository.FlightRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class FlightSearchViewModel(
    private val repository: FlightRepository,
    private val preferencesDataSource: SearchPreferencesDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlightSearchUiState())
    val uiState: StateFlow<FlightSearchUiState> = _uiState.asStateFlow()

    private var suggestionsJob: Job? = null
    private var flightsJob: Job? = null
    private var favoritesJob: Job? = null

    init {
        observeFavorites()
        restoreSavedSearchQuery()
    }

    fun onSearchQueryChanged(query: String) {
        val preparedQuery = query.trim()

        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                errorMessage = null
            )
        }

        if (preparedQuery.isBlank()) {
            onSearchCleared()
        } else {
            searchSuggestions(preparedQuery)
        }
    }

    fun onAirportSelected(airport: Airport) {
        val departureCode = airport.iataCode.prepareCode()

        _uiState.update { state ->
            state.copy(
                searchQuery = departureCode,
                selectedDepartureCode = departureCode,
                suggestions = emptyList(),
                mode = ScreenMode.FLIGHTS,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            preferencesDataSource.saveSearchQuery(departureCode)
        }

        loadFlightsFromAirport(departureCode)
    }

    fun onSearchClicked() {
        val query = _uiState.value.searchQuery.trim()

        if (query.isBlank()) {
            onSearchCleared()
            return
        }

        viewModelScope.launch {
            try {
                val preparedQuery = query.prepareCode()
                val exactAirport = repository.getAirportByCode(preparedQuery)
                val airportForSearch = exactAirport
                    ?: repository.searchAirports(query).first().firstOrNull()

                if (airportForSearch == null) {
                    _uiState.update { state ->
                        state.copy(
                            suggestions = emptyList(),
                            flights = emptyList(),
                            selectedDepartureCode = "",
                            mode = ScreenMode.SUGGESTIONS,
                            isLoading = false,
                            errorMessage = "Airport not found"
                        )
                    }
                } else {
                    onAirportSelected(airportForSearch)
                }
            } catch (_: Exception) {
                showError("Search failed")
            }
        }
    }

    fun onFavoriteClicked(flight: Flight) {
        viewModelScope.launch {
            try {
                if (flight.isFavorite) {
                    repository.removeFavorite(
                        departureCode = flight.departureCode,
                        destinationCode = flight.arrivalCode
                    )
                } else {
                    repository.addFavorite(
                        departureCode = flight.departureCode,
                        destinationCode = flight.arrivalCode
                    )
                }
            } catch (_: Exception) {
                showError("Could not update favorites")
            }
        }
    }

    fun onFavoriteFlightRemoveClicked(favoriteFlight: FavoriteFlight) {
        viewModelScope.launch {
            try {
                repository.removeFavoriteById(favoriteFlight.id)
            } catch (_: Exception) {
                showError("Could not remove flight from favorites")
            }
        }
    }

    private fun searchSuggestions(query: String) {
        suggestionsJob?.cancel()
        flightsJob?.cancel()

        suggestionsJob = repository.searchAirports(query)
            .catch {
                showError("Could not load suggestions")
            }
            .let { flow ->
                viewModelScope.launch {
                    flow.collect { airports ->
                        _uiState.update { state ->
                            state.copy(
                                suggestions = airports,
                                flights = emptyList(),
                                mode = ScreenMode.SUGGESTIONS,
                                isLoading = false,
                                errorMessage = if (airports.isEmpty()) {
                                    "No airports found"
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
    }

    private fun loadFlightsFromAirport(departureCode: String) {
        suggestionsJob?.cancel()
        flightsJob?.cancel()

        val preparedDepartureCode = departureCode.prepareCode()

        _uiState.update { state ->
            state.copy(
                isLoading = true,
                selectedDepartureCode = preparedDepartureCode,
                suggestions = emptyList(),
                flights = emptyList(),
                mode = ScreenMode.FLIGHTS,
                errorMessage = null
            )
        }

        flightsJob = repository.getFlightsFromAirport(preparedDepartureCode)
            .catch {
                showError("Could not load flights")
            }
            .let { flow ->
                viewModelScope.launch {
                    flow.collect { flights ->
                        _uiState.update { state ->
                            state.copy(
                                flights = flights,
                                isLoading = false,
                                mode = ScreenMode.FLIGHTS,
                                errorMessage = if (flights.isEmpty()) {
                                    "No flights found"
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
    }

    private fun observeFavorites() {
        favoritesJob?.cancel()

        favoritesJob = repository.getFavoriteFlights()
            .catch {
                showError("Could not load favorite flights")
            }
            .let { flow ->
                viewModelScope.launch {
                    flow.collect { favorites ->
                        _uiState.update { state ->
                            state.copy(favorites = favorites)
                        }
                    }
                }
            }
    }

    private fun restoreSavedSearchQuery() {
        viewModelScope.launch {
            try {
                val savedQuery = preferencesDataSource.savedSearchQuery.first()

                if (savedQuery.isBlank()) {
                    showFavorites()
                } else {
                    _uiState.update { state ->
                        state.copy(
                            searchQuery = savedQuery,
                            selectedDepartureCode = savedQuery,
                            mode = ScreenMode.FLIGHTS
                        )
                    }

                    loadFlightsFromAirport(savedQuery)
                }
            } catch (_: Exception) {
                showError("Could not restore the last search")
            }
        }
    }

    private fun onSearchCleared() {
        suggestionsJob?.cancel()
        flightsJob?.cancel()

        viewModelScope.launch {
            preferencesDataSource.clearSearchQuery()
        }

        showFavorites()
    }

    private fun showFavorites() {
        _uiState.update { state ->
            state.copy(
                searchQuery = "",
                selectedDepartureCode = "",
                suggestions = emptyList(),
                flights = emptyList(),
                mode = ScreenMode.FAVORITES,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    private fun showError(message: String) {
        _uiState.update { state ->
            state.copy(
                isLoading = false,
                mode = ScreenMode.ERROR,
                errorMessage = message
            )
        }
    }

    private fun String.prepareCode(): String {
        return trim().uppercase(Locale.ROOT)
    }
}
