package com.example.kotlinlab5.data.local.model

import androidx.room.ColumnInfo

data class FavoriteFlightDetails(
    @ColumnInfo(name = "id")
    val id: Int,

    @ColumnInfo(name = "flight_number")
    val flightNumber: String,

    @ColumnInfo(name = "departure_airport_id")
    val departureAirportId: Int,

    @ColumnInfo(name = "departure_code")
    val departureCode: String,

    @ColumnInfo(name = "departure_name")
    val departureName: String,

    @ColumnInfo(name = "arrival_airport_id")
    val arrivalAirportId: Int,

    @ColumnInfo(name = "arrival_code")
    val arrivalCode: String,

    @ColumnInfo(name = "arrival_name")
    val arrivalName: String
)
