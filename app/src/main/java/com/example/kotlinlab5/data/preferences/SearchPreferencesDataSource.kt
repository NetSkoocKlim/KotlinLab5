package com.example.kotlinlab5.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.Locale

private const val SEARCH_PREFERENCES_NAME = "search_preferences"

private val Context.dataStore by preferencesDataStore(
    name = SEARCH_PREFERENCES_NAME
)

class SearchPreferencesDataSource(
    private val context: Context
) {

    val savedSearchQuery: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[LAST_SEARCH_QUERY_KEY].orEmpty()
        }

    suspend fun saveSearchQuery(query: String) {
        val preparedQuery = query.trim().uppercase(Locale.ROOT)

        context.dataStore.edit { preferences ->
            preferences[LAST_SEARCH_QUERY_KEY] = preparedQuery
        }
    }

    suspend fun clearSearchQuery() {
        context.dataStore.edit { preferences ->
            preferences.remove(LAST_SEARCH_QUERY_KEY)
        }
    }

    private companion object {
        val LAST_SEARCH_QUERY_KEY = stringPreferencesKey("last_search_query")
    }
}