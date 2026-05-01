package com.example.kotlinlab5.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.kotlinlab5.data.local.entity.AirportEntity
import com.example.kotlinlab5.data.local.entity.FlightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {

    @Query(
        """
        SELECT *
        FROM airport
        WHERE UPPER(iata_code) LIKE '%' || UPPER(:query) || '%'
           OR UPPER(name) LIKE '%' || UPPER(:query) || '%'
        ORDER BY passengers DESC
        LIMIT :limit
        """
    )
    fun searchAirports(
        query: String,
        limit: Int = 10
    ): Flow<List<AirportEntity>>

    @Query(
        """
        SELECT *
        FROM airport
        WHERE iata_code = :iataCode
        LIMIT 1
        """
    )
    suspend fun getAirportByCode(iataCode: String): AirportEntity?

    @Query(
        """
        SELECT 
            'FL-' || departure.iata_code || '-' || arrival.iata_code AS flight_number,
            departure.id AS departure_airport_id,
            departure.iata_code AS departure_code,
            departure.name AS departure_name,
            arrival.id AS arrival_airport_id,
            arrival.iata_code AS arrival_code,
            arrival.name AS arrival_name,
            CASE 
                WHEN f.id IS NULL THEN 0 
                ELSE 1 
            END AS is_favorite
        FROM airport AS departure
        JOIN airport AS arrival
            ON arrival.iata_code != departure.iata_code
        LEFT JOIN favorite AS f
            ON f.departure_code = departure.iata_code
           AND f.destination_code = arrival.iata_code
        WHERE departure.iata_code = :departureCode
        ORDER BY arrival.passengers DESC
        """
    )
    fun getFlightsFromAirport(departureCode: String): Flow<List<FlightEntity>>
}
