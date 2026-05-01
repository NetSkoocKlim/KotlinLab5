package com.example.kotlinlab5.presentation.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.kotlinlab5.data.local.database.AppDatabase
import com.example.kotlinlab5.data.preferences.SearchPreferencesDataSource
import com.example.kotlinlab5.data.repository.FlightRepositoryImpl


class FlightSearchViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
            val database = AppDatabase.getDatabase(context.applicationContext)

            val repository = FlightRepositoryImpl(
                airportDao = database.airportDao(),
                favoriteDao = database.favoriteDao()
            )

            val preferencesDataSource = SearchPreferencesDataSource(
                context = context.applicationContext
            )

            return FlightSearchViewModel(
                repository = repository,
                preferencesDataSource = preferencesDataSource
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}