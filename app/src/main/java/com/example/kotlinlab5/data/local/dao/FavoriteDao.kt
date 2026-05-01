package com.example.kotlinlab5.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.kotlinlab5.data.local.entity.FavoriteEntity
import com.example.kotlinlab5.data.local.model.FavoriteFlightDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query(
        """
        SELECT
            favorite.id AS id,
            'FL-' || departure.iata_code || '-' || arrival.iata_code AS flight_number,
            departure.id AS departure_airport_id,
            departure.iata_code AS departure_code,
            departure.name AS departure_name,
            arrival.id AS arrival_airport_id,
            arrival.iata_code AS arrival_code,
            arrival.name AS arrival_name
        FROM favorite
        INNER JOIN airport AS departure
            ON departure.iata_code = favorite.departure_code
        INNER JOIN airport AS arrival
            ON arrival.iata_code = favorite.destination_code
        ORDER BY id DESC
        """
    )
    fun getAllFavorites(): Flow<List<FavoriteFlightDetails>>

    @Query(
        """
        SELECT *
        FROM favorite
        WHERE departure_code = :departureCode
        ORDER BY id DESC
        """
    )
    fun getFavoritesByDepartureCode(
        departureCode: String
    ): Flow<List<FavoriteEntity>>

    @Query(
        """
        SELECT EXISTS(
            SELECT 1
            FROM favorite
            WHERE departure_code = :departureCode
              AND destination_code = :destinationCode
        )
        """
    )
    fun isFavorite(
        departureCode: String,
        destinationCode: String
    ): Flow<Boolean>

    @Query(
        """
        INSERT INTO favorite (departure_code, destination_code)
        SELECT :departureCode, :destinationCode
        WHERE NOT EXISTS (
            SELECT 1
            FROM favorite
            WHERE departure_code = :departureCode
              AND destination_code = :destinationCode
        )
        """
    )
    suspend fun insertFavoriteIfNotExists(
        departureCode: String,
        destinationCode: String
    )

    @Query(
        """
        DELETE FROM favorite
        WHERE departure_code = :departureCode
          AND destination_code = :destinationCode
        """
    )
    suspend fun deleteFavorite(
        departureCode: String,
        destinationCode: String
    )

    @Query(
        """
        DELETE FROM favorite
        WHERE id = :id
        """
    )
    suspend fun deleteFavoriteById(id: Int)
}
