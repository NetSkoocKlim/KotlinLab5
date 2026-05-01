package com.example.kotlinlab5.domain.model

data class FavoriteFlight(
    val id: Int,
    val flightNumber: String,
    val departureAirportId: Int,
    val departureCode: String,
    val departureName: String,
    val arrivalAirportId: Int,
    val arrivalCode: String,
    val arrivalName: String
)
