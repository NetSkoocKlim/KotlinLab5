package com.example.kotlinlab5.domain.model

data class Flight(
    val flightNumber: String,
    val departureAirportId: Int,
    val departureCode: String,
    val departureName: String,
    val arrivalAirportId: Int,
    val arrivalCode: String,
    val arrivalName: String,
    val isFavorite: Boolean
)
