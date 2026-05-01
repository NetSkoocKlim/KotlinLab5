package com.example.kotlinlab5.presentation.main

import com.example.kotlinlab5.domain.model.Airport
import com.example.kotlinlab5.domain.model.FavoriteFlight
import com.example.kotlinlab5.domain.model.Flight

data class FlightSearchUiState(
    val searchQuery: String = "",
    val selectedDepartureCode: String = "",
    val suggestions: List<Airport> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val favorites: List<FavoriteFlight> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val mode: ScreenMode = ScreenMode.FAVORITES
)