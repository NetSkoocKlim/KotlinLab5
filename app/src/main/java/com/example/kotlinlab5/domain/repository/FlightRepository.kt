package com.example.kotlinlab5.domain.repository

import com.example.kotlinlab5.domain.model.Airport
import com.example.kotlinlab5.domain.model.FavoriteFlight
import com.example.kotlinlab5.domain.model.Flight
import kotlinx.coroutines.flow.Flow

interface FlightRepository {

    fun searchAirports(query: String): Flow<List<Airport>>

    suspend fun getAirportByCode(iataCode: String): Airport?

    fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>>

    fun getFavoriteFlights(): Flow<List<FavoriteFlight>>

    suspend fun addFavorite(
        departureCode: String,
        destinationCode: String
    )

    suspend fun removeFavorite(
        departureCode: String,
        destinationCode: String
    )

    suspend fun removeFavoriteById(id: Int)
}