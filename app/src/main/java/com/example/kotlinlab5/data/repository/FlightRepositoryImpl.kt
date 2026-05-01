package com.example.kotlinlab5.data.repository

import com.example.kotlinlab5.data.local.dao.AirportDao
import com.example.kotlinlab5.data.local.dao.FavoriteDao
import com.example.kotlinlab5.data.local.entity.AirportEntity
import com.example.kotlinlab5.data.local.entity.FlightEntity
import com.example.kotlinlab5.data.local.model.FavoriteFlightDetails
import com.example.kotlinlab5.domain.model.Airport
import com.example.kotlinlab5.domain.model.FavoriteFlight
import com.example.kotlinlab5.domain.model.Flight
import com.example.kotlinlab5.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class FlightRepositoryImpl(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) : FlightRepository {

    override fun searchAirports(query: String): Flow<List<Airport>> {
        val preparedQuery = query.trim()

        return airportDao.searchAirports(preparedQuery)
            .map { airports ->
                airports.map { airportEntity ->
                    airportEntity.toDomain()
                }
            }
    }

    override suspend fun getAirportByCode(iataCode: String): Airport? {
        val preparedCode = iataCode.prepareCode()

        return airportDao.getAirportByCode(preparedCode)?.toDomain()
    }

    override fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>> {
        val preparedDepartureCode = departureCode.prepareCode()

        return airportDao.getFlightsFromAirport(preparedDepartureCode)
            .map { flights ->
                flights.map { flight ->
                    flight.toDomain()
                }
            }
    }

    override fun getFavoriteFlights(): Flow<List<FavoriteFlight>> {
        return favoriteDao.getAllFavorites()
            .map { favorites ->
                favorites.map { favoriteFlight ->
                    favoriteFlight.toDomain()
                }
            }
    }

    override suspend fun addFavorite(
        departureCode: String,
        destinationCode: String
    ) {
        favoriteDao.insertFavoriteIfNotExists(
            departureCode = departureCode.prepareCode(),
            destinationCode = destinationCode.prepareCode()
        )
    }

    override suspend fun removeFavorite(
        departureCode: String,
        destinationCode: String
    ) {
        favoriteDao.deleteFavorite(
            departureCode = departureCode.prepareCode(),
            destinationCode = destinationCode.prepareCode()
        )
    }

    override suspend fun removeFavoriteById(id: Int) {
        favoriteDao.deleteFavoriteById(id)
    }

    private fun AirportEntity.toDomain(): Airport {
        return Airport(
            id = id,
            iataCode = iataCode,
            name = name,
            passengers = passengers
        )
    }

    private fun FlightEntity.toDomain(): Flight {
        return Flight(
            flightNumber = flightNumber,
            departureAirportId = departureAirportId,
            departureCode = departureCode,
            departureName = departureName,
            arrivalAirportId = arrivalAirportId,
            arrivalCode = arrivalCode,
            arrivalName = arrivalName,
            isFavorite = isFavorite
        )
    }

    private fun FavoriteFlightDetails.toDomain(): FavoriteFlight {
        return FavoriteFlight(
            id = id,
            flightNumber = flightNumber,
            departureAirportId = departureAirportId,
            departureCode = departureCode,
            departureName = departureName,
            arrivalAirportId = arrivalAirportId,
            arrivalCode = arrivalCode,
            arrivalName = arrivalName
        )
    }

    private fun String.prepareCode(): String {
        return trim().uppercase(Locale.ROOT)
    }
}
